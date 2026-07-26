package com.payment.agent.tool.domain.model;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Order query tool result.
 */
public record OrderToolResult(
        String orderNo,
        String orderStatus,
        String paymentChannel,
        String refundStatus,
        String errorCode,
        String refundNo,
        Long amountFen
) {

    public String channel() {
        return paymentChannel;
    }
}
