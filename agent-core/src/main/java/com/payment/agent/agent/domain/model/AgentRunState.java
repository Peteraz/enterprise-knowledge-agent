package com.payment.agent.agent.domain.model;

import com.payment.agent.agent.domain.enums.AgentRunStatus;
import com.payment.agent.agent.domain.enums.AgentStepType;
import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 智能体运行状态数据模型。
 */
@Data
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
}
