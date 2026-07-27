package com.payment.agent.tool.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.payment.agent.tool.domain.entity.ToolErrorCodeEntity;
import com.payment.agent.tool.domain.entity.ToolOrderEntity;
import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import com.payment.agent.tool.mapper.ToolErrorCodeMapper;
import com.payment.agent.tool.mapper.ToolOrderMapper;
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

    private static final int ENABLED_STATUS = 1;

    private final ToolOrderMapper toolOrderMapper;
    private final ToolErrorCodeMapper toolErrorCodeMapper;

    public PaymentToolServiceImpl(ToolOrderMapper toolOrderMapper, ToolErrorCodeMapper toolErrorCodeMapper) {
        this.toolOrderMapper = toolOrderMapper;
        this.toolErrorCodeMapper = toolErrorCodeMapper;
    }

    @Override
    @Tool(name = "queryOrder", description = "Query order status, payment channel and refund status by order number.")
    public OrderToolResult queryOrder(
            @ToolParam(description = "Payment order number, for example 10086") String orderNo
    ) {
        ToolOrderEntity order = toolOrderMapper.selectOne(new QueryWrapper<ToolOrderEntity>()
                .eq("order_no", orderNo)
                .eq("status", ENABLED_STATUS)
                .last("limit 1"));
        if (order == null) {
            return new OrderToolResult(
                    orderNo,
                    "NOT_FOUND",
                    "-",
                    "UNKNOWN",
                    "ORDER_NOT_FOUND",
                    "-",
                    0L
            );
        }
        return new OrderToolResult(
                order.getOrderNo(),
                order.getOrderStatus(),
                order.getPaymentChannel(),
                order.getRefundStatus(),
                order.getErrorCode(),
                order.getRefundNo(),
                order.getAmountFen()
        );
    }

    @Override
    @Tool(name = "queryErrorCode", description = "Query payment error code meaning, root cause and handling suggestion.")
    public ErrorCodeToolResult queryErrorCode(
            @ToolParam(description = "Payment channel error code") String code
    ) {
        ToolErrorCodeEntity errorCode = toolErrorCodeMapper.selectOne(new QueryWrapper<ToolErrorCodeEntity>()
                .eq("error_code", code)
                .eq("status", ENABLED_STATUS)
                .last("limit 1"));
        if (errorCode == null) {
            return new ErrorCodeToolResult(
                    code,
                    "Unknown error code.",
                    "The enterprise error-code dictionary has no matching active rule.",
                    "Keep the original request, order number and error code, then submit to developer support.",
                    "Unknown error codes must be escalated to developer support."
            );
        }
        return new ErrorCodeToolResult(
                errorCode.getErrorCode(),
                errorCode.getDescription(),
                errorCode.getReason(),
                errorCode.getSuggestion(),
                errorCode.getEscalationPolicy()
        );
    }
}
