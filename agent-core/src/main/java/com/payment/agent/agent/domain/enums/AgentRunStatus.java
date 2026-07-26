package com.payment.agent.agent.domain.enums;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Agent run lifecycle status.
 */
public enum AgentRunStatus {

    STARTED,
    INTENT_RECOGNIZED,
    TOOL_REQUIRED,
    TOOL_EXECUTED,
    RAG_RETRIEVED,
    COMPLETED,
    FAILED
}
