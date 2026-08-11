package com.payment.agent.agent.api.response;

import com.payment.agent.agent.domain.model.AgentStep;
import java.util.List;

/**
 * 智能体聊天响应参数。
 */
public final class AgentChatResponse {
    private final String runId;
    private final String status;
    private final String intent;
    private final String answer;
    private final List<AgentStep> steps;

    @com.fasterxml.jackson.annotation.JsonCreator
    public AgentChatResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("runId") String runId,
            @com.fasterxml.jackson.annotation.JsonProperty("status") String status,
            @com.fasterxml.jackson.annotation.JsonProperty("intent") String intent,
            @com.fasterxml.jackson.annotation.JsonProperty("answer") String answer,
            @com.fasterxml.jackson.annotation.JsonProperty("steps") List<AgentStep> steps
    ) {
        this.runId = runId;
        this.status = status;
        this.intent = intent;
        this.answer = answer;
        this.steps = steps;
    }

    public String runId() {
        return runId;
    }

    public String getRunId() {
        return runId;
    }

    public String status() {
        return status;
    }

    public String getStatus() {
        return status;
    }

    public String intent() {
        return intent;
    }

    public String getIntent() {
        return intent;
    }

    public String answer() {
        return answer;
    }

    public String getAnswer() {
        return answer;
    }

    public List<AgentStep> steps() {
        return steps;
    }

    public List<AgentStep> getSteps() {
        return steps;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AgentChatResponse)) {
            return false;
        }
        AgentChatResponse that = (AgentChatResponse) other;
        return java.util.Objects.equals(runId, that.runId) && java.util.Objects.equals(status, that.status) && java.util.Objects.equals(intent, that.intent) && java.util.Objects.equals(answer, that.answer) && java.util.Objects.equals(steps, that.steps);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(runId, status, intent, answer, steps);
    }

    @Override
    public String toString() {
        return "AgentChatResponse[" + "runId=" + runId + ", " + "status=" + status + ", " + "intent=" + intent + ", " + "answer=" + answer + ", " + "steps=" + steps + ']';
    }


}
