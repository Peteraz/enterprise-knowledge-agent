package com.payment.agent.tool.service;

import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Payment domain tools available to the Agent.
 */
public interface PaymentToolService {

    OrderToolResult queryOrder(String orderNo);

    ErrorCodeToolResult queryErrorCode(String code);
}
