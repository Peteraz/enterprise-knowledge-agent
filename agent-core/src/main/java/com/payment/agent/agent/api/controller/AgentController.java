package com.payment.agent.agent.api.controller;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.api.response.AgentChatResponse;
import com.payment.agent.agent.api.response.AgentChatStreamEvent;
import com.payment.agent.agent.service.AgentOrchestrator;
import com.payment.agent.common.api.ApiResult;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Payment Agent API.
 */
@Validated
@RestController
public class AgentController {

    private final AgentOrchestrator agentOrchestrator;

    public AgentController(AgentOrchestrator agentOrchestrator) {
        this.agentOrchestrator = agentOrchestrator;
    }

    @PostMapping("/agent/chat")
    public ApiResult<AgentChatResponse> chat(@Valid @RequestBody AgentChatRequest request) {
        return ApiResult.success(agentOrchestrator.run(request));
    }

    @PostMapping(value = "/agent/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody AgentChatRequest request) {
        SseEmitter emitter = new SseEmitter(120_000L);
        CompletableFuture.runAsync(() -> streamChat(request, emitter));
        return emitter;
    }

    private void streamChat(AgentChatRequest request, SseEmitter emitter) {
        try {
            send(emitter, AgentChatStreamEvent.stage("Thinking..."));
            send(emitter, AgentChatStreamEvent.stage("Tool Calling..."));
            send(emitter, AgentChatStreamEvent.stage("Knowledge Search..."));
            send(emitter, AgentChatStreamEvent.stage("Generate Answer..."));

            AgentChatResponse response = agentOrchestrator.run(request);
            send(emitter, AgentChatStreamEvent.metadata(response));
            for (String token : splitAnswer(response.answer())) {
                send(emitter, AgentChatStreamEvent.delta(token));
            }
            send(emitter, AgentChatStreamEvent.done(response));
            emitter.complete();
        } catch (Exception exception) {
            try {
                send(emitter, AgentChatStreamEvent.error(exception.getMessage()));
            } catch (IOException ignored) {
                // Client connection may already be closed.
            }
            emitter.completeWithError(exception);
        }
    }

    private void send(SseEmitter emitter, AgentChatStreamEvent event) throws IOException {
        emitter.send(SseEmitter.event().name(event.type()).data(event));
    }

    private String[] splitAnswer(String answer) {
        if (answer == null || answer.isBlank()) {
            return new String[]{""};
        }
        return answer.split("(?<=\\n)|(?<=。)|(?<=；)|(?<=，)|(?<=,)|(?<=\\.)|(?<=\\s)", -1);
    }
}
