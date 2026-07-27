package com.payment.agent.agent.api.controller;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.api.response.AgentChatResponse;
import com.payment.agent.agent.api.response.AgentChatStreamEvent;
import com.payment.agent.agent.service.AgentOrchestrator;
import com.payment.agent.common.api.ApiResult;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import jakarta.validation.Valid;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.concurrent.CompletableFuture;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description 企业助手 Agent API，提供普通问答和 SSE 流式问答入口。
 */
@Validated
@RestController
public class AgentController {

    private final AgentOrchestrator agentOrchestrator;
    private final KnowledgeSpaceService knowledgeSpaceService;

    public AgentController(AgentOrchestrator agentOrchestrator, KnowledgeSpaceService knowledgeSpaceService) {
        this.agentOrchestrator = agentOrchestrator;
        this.knowledgeSpaceService = knowledgeSpaceService;
    }

    @PostMapping("/agent/chat")
    public ApiResult<AgentChatResponse> chat(@Valid @RequestBody AgentChatRequest request, Authentication authentication) {
        knowledgeSpaceService.validateReadable(currentUserId(authentication), resolvedSpaceId(request));
        return ApiResult.success(agentOrchestrator.run(resolveRequest(request)));
    }

    @PostMapping(value = "/agent/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody AgentChatRequest request, Authentication authentication) {
        knowledgeSpaceService.validateReadable(currentUserId(authentication), resolvedSpaceId(request));
        SseEmitter emitter = new SseEmitter(120_000L);
        SecurityContext securityContext = SecurityContextHolder.getContext();
        CompletableFuture.runAsync(() -> {
            SecurityContextHolder.setContext(securityContext);
            try {
                streamChat(resolveRequest(request), emitter);
            } finally {
                SecurityContextHolder.clearContext();
            }
        });
        return emitter;
    }

    private void streamChat(AgentChatRequest request, SseEmitter emitter) {
        try {
            // 先推送阶段事件，前端可以立即展示 Agent 正在推理、调用工具和检索知识库。
            send(emitter, AgentChatStreamEvent.stage("Thinking..."));
            send(emitter, AgentChatStreamEvent.stage("Tool Calling..."));
            send(emitter, AgentChatStreamEvent.stage("Knowledge Search..."));
            send(emitter, AgentChatStreamEvent.stage("Generate Answer..."));

            AgentChatResponse response = agentOrchestrator.stream(
                    request,
                    token -> sendUnchecked(emitter, AgentChatStreamEvent.delta(token))
            );
            send(emitter, AgentChatStreamEvent.metadata(response));
            send(emitter, AgentChatStreamEvent.done(response));
            emitter.complete();
        } catch (Exception exception) {
            try {
                send(emitter, AgentChatStreamEvent.error(exception.getMessage()));
            } catch (IOException ignored) {
                // 客户端连接可能已经关闭，这里只需要结束服务端 emitter。
            }
            emitter.completeWithError(exception);
        }
    }

    private void send(SseEmitter emitter, AgentChatStreamEvent event) throws IOException {
        emitter.send(SseEmitter.event().name(event.type()).data(event));
    }

    private void sendUnchecked(SseEmitter emitter, AgentChatStreamEvent event) {
        try {
            send(emitter, event);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private AgentChatRequest resolveRequest(AgentChatRequest request) {
        return new AgentChatRequest(request.message(), resolvedSpaceId(request), request.conversationId());
    }

    private Long resolvedSpaceId(AgentChatRequest request) {
        return request.spaceId() == null ? KnowledgeSpaceService.DEFAULT_SPACE_ID : request.spaceId();
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        return user.userId();
    }
}
