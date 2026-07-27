package com.payment.agent.tool.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.payment.agent.tool.domain.entity.ToolErrorCodeEntity;
import com.payment.agent.tool.domain.entity.ToolOrderEntity;
import com.payment.agent.tool.mapper.ToolErrorCodeMapper;
import com.payment.agent.tool.mapper.ToolOrderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 工具服务测试。
 */
@ExtendWith(MockitoExtension.class)
class PaymentToolServiceImplTest {

    @Mock
    private ToolOrderMapper toolOrderMapper;

    @Mock
    private ToolErrorCodeMapper toolErrorCodeMapper;

    @Test
    void queryOrderShouldUsePersistedToolData() {
        PaymentToolServiceImpl service = new PaymentToolServiceImpl(toolOrderMapper, toolErrorCodeMapper);
        ToolOrderEntity order = new ToolOrderEntity();
        order.setOrderNo("10086");
        order.setOrderStatus("PAID");
        order.setPaymentChannel("ALIPAY");
        order.setRefundStatus("FAILED");
        order.setErrorCode("BALANCE_NOT_ENOUGH");
        order.setRefundNo("RF001");
        order.setAmountFen(19900L);
        when(toolOrderMapper.selectOne(any())).thenReturn(order);

        var result = service.queryOrder("10086");

        assertEquals("10086", result.orderNo());
        assertEquals("BALANCE_NOT_ENOUGH", result.errorCode());
        assertEquals(19900L, result.amountFen());
    }

    @Test
    void queryErrorCodeShouldUsePersistedDictionaryData() {
        PaymentToolServiceImpl service = new PaymentToolServiceImpl(toolOrderMapper, toolErrorCodeMapper);
        ToolErrorCodeEntity errorCode = new ToolErrorCodeEntity();
        errorCode.setErrorCode("BALANCE_NOT_ENOUGH");
        errorCode.setDescription("balance not enough");
        errorCode.setReason("channel balance is low");
        errorCode.setSuggestion("recharge and retry");
        errorCode.setEscalationPolicy("escalate to finance");
        when(toolErrorCodeMapper.selectOne(any())).thenReturn(errorCode);

        var result = service.queryErrorCode("BALANCE_NOT_ENOUGH");

        assertEquals("BALANCE_NOT_ENOUGH", result.errorCode());
        assertEquals("recharge and retry", result.suggestion());
    }
}
