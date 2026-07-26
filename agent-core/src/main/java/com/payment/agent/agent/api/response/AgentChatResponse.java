package com.payment.agent.agent.api.response;

import com.payment.agent.agent.domain.model.AgentStep;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Agent chat response with ReAct trace.
 */
public record AgentChatResponse(
        String runId,
        String status,
        String intent,
        String answer,
        List<AgentStep> steps
) {
}
