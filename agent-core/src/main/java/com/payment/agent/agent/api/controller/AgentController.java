package com.payment.agent.agent.api.controller;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.api.response.AgentChatResponse;
import com.payment.agent.agent.api.response.AgentChatStreamEvent;
import com.payment.agent.agent.config.AgentStreamingProperties;
import com.payment.agent.agent.service.AgentOrchestrator;
import com.payment.agent.common.ai.AiCallCancelledException;
import com.payment.agent.common.api.ApiResult;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.common.observability.RequestCorrelation;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import jakarta.validation.Valid;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 智能体会话接口。调用方必须拥有聊天权限，且是目标知识空间的有效成员。
 */
@Validated
@RestController
@PreAuthorize("hasAuthority('chat:use')")
public class AgentController {

    private static final Logger log = LoggerFactory.getLogger(AgentController.class);

    private final AgentOrchestrator agentOrchestrator;
    private final KnowledgeSpaceService knowledgeSpaceService;
    private final AsyncTaskExecutor sseTaskExecutor;
    private final AgentStreamingProperties streamingProperties;

    public AgentController(AgentOrchestrator agentOrchestrator, KnowledgeSpaceService knowledgeSpaceService,
            @Qualifier("agentSseTaskExecutor") AsyncTaskExecutor sseTaskExecutor, AgentStreamingProperties streamingProperties) {
        this.agentOrchestrator = agentOrchestrator;
        this.knowledgeSpaceService = knowledgeSpaceService;
        this.sseTaskExecutor = sseTaskExecutor;
        this.streamingProperties = streamingProperties;
    }

    @PostMapping("/agent/chat")
    public ApiResult<AgentChatResponse> chat(@Valid @RequestBody AgentChatRequest request, Authentication authentication) {
        knowledgeSpaceService.validateReadable(currentUserId(authentication), resolvedSpaceId(request));
        return ApiResult.success(agentOrchestrator.run(resolveRequest(request)));
    }

    @PostMapping(value = "/agent/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody AgentChatRequest request, Authentication authentication) {
        knowledgeSpaceService.validateReadable(currentUserId(authentication), resolvedSpaceId(request));
        SseEmitter emitter = new SseEmitter(streamingProperties.getTimeout().toMillis());
        AtomicBoolean cancelled = new AtomicBoolean(false);
        AtomicReference<Future<?>> taskReference = new AtomicReference<>();
        Runnable cancelTask = () -> cancelTask(taskReference, cancelled);
        emitter.onTimeout(cancelTask);
        emitter.onCompletion(cancelTask);
        emitter.onError(error -> cancelTask.run());

        SecurityContext securityContext = copySecurityContext();
        String requestId = RequestCorrelation.currentRequestId();
        try {
            Future<?> task = sseTaskExecutor.submit(() -> {
                if (cancelled.get()) {
                    return;
                }
                SecurityContextHolder.setContext(securityContext);
                if (requestId != null) {
                    MDC.put(RequestCorrelation.MDC_REQUEST_ID, requestId);
                }
                try {
                    streamChat(resolveRequest(request), emitter, cancelled);
                } finally {
                    MDC.remove(RequestCorrelation.MDC_REQUEST_ID);
                    SecurityContextHolder.clearContext();
                }
            });
            taskReference.set(task);
            if (cancelled.get()) {
                task.cancel(true);
            }
        } catch (TaskRejectedException exception) {
            log.warn("agent_stream_rejected reason=task_queue_full", exception);
            emitter.completeWithError(new BusinessException(ErrorCode.INTERNAL_ERROR, "流式请求过多，请稍后重试"));
        }
        return emitter;
    }

    private SecurityContext copySecurityContext() {
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(SecurityContextHolder.getContext().getAuthentication());
        return securityContext;
    }

    private void cancelTask(AtomicReference<Future<?>> taskReference, AtomicBoolean cancelled) {
        cancelled.set(true);
        Future<?> task = taskReference.get();
        if (task != null && !task.isDone()) {
            task.cancel(true);
        }
    }

    private void streamChat(AgentChatRequest request, SseEmitter emitter, AtomicBoolean cancelled) {
        try {
            assertActive(cancelled);
            send(emitter, AgentChatStreamEvent.stage("思考中..."));
            send(emitter, AgentChatStreamEvent.stage("调用工具中..."));
            send(emitter, AgentChatStreamEvent.stage("检索知识库中..."));
            send(emitter, AgentChatStreamEvent.stage("生成回答中..."));

            AgentChatResponse response = agentOrchestrator.stream(
                    request,
                    token -> {
                        assertActive(cancelled);
                        sendUnchecked(emitter, AgentChatStreamEvent.delta(token));
                    }
            );
            assertActive(cancelled);
            send(emitter, AgentChatStreamEvent.metadata(response));
            send(emitter, AgentChatStreamEvent.done(response));
            emitter.complete();
        } catch (AiCallCancelledException exception) {
            emitter.complete();
        } catch (Exception exception) {
            if (cancelled.get() || Thread.currentThread().isInterrupted()) {
                emitter.complete();
                return;
            }
            log.error("agent_stream_failed", exception);
            try {
                send(emitter, AgentChatStreamEvent.error("流式处理失败，请稍后重试"));
            } catch (IOException ignored) {
                // 客户端已断开，无需继续发送错误事件。
            }
            emitter.completeWithError(exception);
        }
    }

    private void assertActive(AtomicBoolean cancelled) {
        if (cancelled.get() || Thread.currentThread().isInterrupted()) {
            throw new AiCallCancelledException();
        }
    }

    private void send(SseEmitter emitter, AgentChatStreamEvent event) throws IOException {
        emitter.send(SseEmitter.event().name(event.getType()).data(event));
    }

    private void sendUnchecked(SseEmitter emitter, AgentChatStreamEvent event) {
        try {
            send(emitter, event);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * 保持默认知识空间的历史行为，并在使用前完成空间权限校验。
     */
    private AgentChatRequest resolveRequest(AgentChatRequest request) {
        return new AgentChatRequest(request.getMessage(), resolvedSpaceId(request), request.getConversationId());
    }

    private Long resolvedSpaceId(AgentChatRequest request) {
        return request.getSpaceId() == null ? KnowledgeSpaceService.DEFAULT_SPACE_ID : request.getSpaceId();
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        return ((AuthenticatedUser) authentication.getPrincipal()).getUserId();
    }
}
