package com.payment.agent.agent.api.response;

import com.payment.agent.agent.domain.model.AgentStep;
import lombok.Data;

import java.util.List;

/**
 * 智能体流式聊天的 SSE 事件载荷。
 */
@Data
public class AgentChatStreamEvent {

    private final String type;
    private final String content;
    private final String runId;
    private final String status;
    private final String intent;
    private final List<AgentStep> steps;

    public AgentChatStreamEvent(
            String type,
            String content,
            String runId,
            String status,
            String intent,
            List<AgentStep> steps
    ) {
        this.type = type;
        this.content = content;
        this.runId = runId;
        this.status = status;
        this.intent = intent;
        this.steps = steps;
    }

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
