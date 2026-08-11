package com.payment.agent.agent.domain.enums;

/**
 * 智能体运行枚举定义。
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
