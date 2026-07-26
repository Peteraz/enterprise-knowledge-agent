package com.payment.agent.agent.api.response;

import com.payment.agent.agent.domain.model.AgentStep;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Server-sent event payload for streaming Agent chat.
 */
public record AgentChatStreamEvent(
        String type,
        String content,
        String runId,
        String status,
        String intent,
        List<AgentStep> steps
) {

    public static AgentChatStreamEvent stage(String content) {
        return new AgentChatStreamEvent("stage", content, null, null, null, null);
    }

    public static AgentChatStreamEvent delta(String content) {
        return new AgentChatStreamEvent("delta", content, null, null, null, null);
    }

    public static AgentChatStreamEvent metadata(AgentChatResponse response) {
        return new AgentChatStreamEvent(
                "metadata",
                null,
                response.runId(),
                response.status(),
                response.intent(),
                response.steps()
        );
    }

    public static AgentChatStreamEvent done(AgentChatResponse response) {
        return new AgentChatStreamEvent(
                "done",
                null,
                response.runId(),
                response.status(),
                response.intent(),
                response.steps()
        );
    }

    public static AgentChatStreamEvent error(String content) {
        return new AgentChatStreamEvent("error", content, null, null, null, null);
    }
}
