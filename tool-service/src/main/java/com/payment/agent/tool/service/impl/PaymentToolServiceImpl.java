package com.payment.agent.tool.service.impl;

import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import com.payment.agent.tool.service.PaymentToolService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Payment domain tools for Spring AI function calling.
 */
@Service
public class PaymentToolServiceImpl implements PaymentToolService {

    @Override
    @Tool(name = "queryOrder", description = "Query order status, payment channel and refund status by order number.")
    public OrderToolResult queryOrder(
            @ToolParam(description = "Payment order number, for example 10086") String orderNo
    ) {
        if ("10086".equals(orderNo)) {
            return new OrderToolResult(
                    "10086",
                    "PAID",
                    "ALIPAY",
                    "FAILED",
                    "BALANCE_NOT_ENOUGH",
                    "RF202607260001",
                    19900L
            );
        }
        return new OrderToolResult(
                orderNo,
                "PAID",
                "WECHAT_PAY",
                "FAILED",
                "RISK_REJECTED",
                "RF-MOCK-" + orderNo,
                9900L
        );
    }

    @Override
    @Tool(name = "queryErrorCode", description = "Query payment error code meaning, root cause and handling suggestion.")
    public ErrorCodeToolResult queryErrorCode(
            @ToolParam(description = "Payment channel error code") String code
    ) {
        return switch (code) {
            case "BALANCE_NOT_ENOUGH" -> new ErrorCodeToolResult(
                    code,
                    "Merchant channel balance is insufficient and the channel rejected the refund.",
                    "The payment channel account does not have enough balance for original-route refund.",
                    "Ask finance to recharge the channel account, then retry the refund.",
                    "Escalate to finance and developer support if the same order fails more than twice or amount exceeds 5000 CNY."
            );
            case "RISK_REJECTED" -> new ErrorCodeToolResult(
                    code,
                    "The payment channel risk-control system rejected the refund.",
                    "The refund request matched channel-side risk-control rules.",
                    "Create a developer support ticket and check channel risk-control details; use manual refund if needed.",
                    "Escalate to developer support for complaints or high-value orders."
            );
            default -> new ErrorCodeToolResult(
                    code,
                    "Unknown payment channel error code.",
                    "The local payment error-code dictionary has no matching rule.",
                    "Keep order number, refund number, channel and error code, then submit to developer support.",
                    "Unknown error codes must be escalated to developer support."
            );
        };
    }
}
