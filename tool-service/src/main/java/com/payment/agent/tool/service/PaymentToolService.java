package com.payment.agent.tool.service;

import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;

/**
 * 支付工具服务接口。
 */
public interface PaymentToolService {

    OrderToolResult queryOrder(String orderNo);

    ErrorCodeToolResult queryErrorCode(String code);
}
