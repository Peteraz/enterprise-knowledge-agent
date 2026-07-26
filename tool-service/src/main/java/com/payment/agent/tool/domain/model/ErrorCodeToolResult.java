package com.payment.agent.tool.domain.model;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Payment error code lookup result.
 */
public record ErrorCodeToolResult(
        String errorCode,
        String description,
        String reason,
        String suggestion,
        String escalationPolicy
) {
}
