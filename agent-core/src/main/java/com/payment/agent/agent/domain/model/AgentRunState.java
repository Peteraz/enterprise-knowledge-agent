package com.payment.agent.agent.domain.model;

import com.payment.agent.agent.domain.enums.AgentRunStatus;
import com.payment.agent.agent.domain.enums.AgentStepType;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Mutable state for one Agent execution.
 */
public class AgentRunState {

    private final String runId = UUID.randomUUID().toString();

    private final String userMessage;

    private final Long spaceId;

    private final List<AgentStep> steps = new ArrayList<>();

    private AgentRunStatus status = AgentRunStatus.STARTED;

    private String intent;

    private String answer;

    public AgentRunState(String userMessage, Long spaceId) {
        this.userMessage = userMessage;
        this.spaceId = spaceId;
    }

    public void addStep(AgentStepType type, String name, String content) {
        steps.add(new AgentStep(steps.size() + 1, type, name, content, Instant.now()));
    }

    public String getRunId() {
        return runId;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public List<AgentStep> getSteps() {
        return List.copyOf(steps);
    }

    public AgentRunStatus getStatus() {
        return status;
    }

    public void setStatus(AgentRunStatus status) {
        this.status = status;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }
}
