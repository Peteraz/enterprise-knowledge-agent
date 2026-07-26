package com.payment.agent.agent.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.domain.enums.AgentStepType;
import com.payment.agent.agent.repository.InMemoryAgentStateRepository;
import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ChatModel;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Unit tests for enterprise assistant orchestration.
 */
@ExtendWith(MockitoExtension.class)
class PaymentAgentOrchestratorTest {

    @Mock
    private ChatModel chatModel;

    @Mock
    private PaymentToolService paymentToolService;

    @Mock
    private KnowledgeToolService knowledgeToolService;

    @Test
    void runShouldProduceReActTraceForRefundFailure() {
        PaymentAgentOrchestrator orchestrator = new PaymentAgentOrchestrator(
                chatModel,
                paymentToolService,
                knowledgeToolService,
                new InMemoryAgentStateRepository()
        );

        when(chatModel.call(contains("intent classifier"))).thenReturn("REFUND_FAILED");
        when(paymentToolService.queryOrder("10086")).thenReturn(new OrderToolResult(
                "10086",
                "PAID",
                "ALIPAY",
                "FAILED",
                "BALANCE_NOT_ENOUGH",
                "RF001",
                19900L
        ));
        when(paymentToolService.queryErrorCode("BALANCE_NOT_ENOUGH")).thenReturn(new ErrorCodeToolResult(
                "BALANCE_NOT_ENOUGH",
                "商户渠道余额不足",
                "渠道余额不足",
                "通知财务充值后重新退款",
                "重复失败超过 2 次升级"
        ));
        when(knowledgeToolService.searchKnowledge(any())).thenReturn(new KnowledgeToolResult(
                "refund failure",
                List.of(new KnowledgeToolResult.KnowledgeHit(
                        11L,
                        22L,
                        1L,
                        "退款失败处理 SOP",
                        "余额不足时通知财务充值后重新发起退款。",
                        1.91
                ))
        ));
        when(chatModel.call(contains("AI Enterprise Knowledge Hub Assistant"))).thenReturn("结论：渠道余额不足，充值后重新发起退款。");

        var response = orchestrator.run(new AgentChatRequest("订单10086退款失败怎么办？", 1L));

        assertEquals("COMPLETED", response.status());
        assertEquals("REFUND_FAILED", response.intent());
        assertEquals("结论：渠道余额不足，充值后重新发起退款。", response.answer());
        assertTrue(response.steps().stream().anyMatch(step -> step.type() == AgentStepType.THOUGHT));
        assertTrue(response.steps().stream().anyMatch(step -> step.type() == AgentStepType.ACTION));
        assertTrue(response.steps().stream().anyMatch(step -> step.type() == AgentStepType.OBSERVATION));
        assertTrue(response.steps().stream().anyMatch(step -> step.name().equals("queryOrder")));
        assertTrue(response.steps().stream().anyMatch(step -> step.name().equals("queryErrorCode")));
        assertTrue(response.steps().stream().anyMatch(step -> step.name().equals("searchKnowledge")));
    }
}
