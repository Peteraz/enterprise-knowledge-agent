package com.payment.agent.agent.domain.model;

import com.payment.agent.agent.domain.enums.AgentStepType;
import java.time.Instant;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description One ReAct step in an Agent run.
 */
public record AgentStep(
        int sequence,
        AgentStepType type,
        String name,
        String content,
        Instant createdAt
) {
}
