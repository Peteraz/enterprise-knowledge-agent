package com.payment.agent.agent.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.config.AgentIntentRoutingProperties;
import com.payment.agent.agent.domain.enums.AgentStepType;
import com.payment.agent.agent.repository.InMemoryAgentStateRepository;
import com.payment.agent.common.ai.AiChatService;
import com.payment.agent.memory.service.LongTermMemoryService;
import com.payment.agent.memory.service.MemoryService;
import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 支付智能体编排器单元测试。
 */
@ExtendWith(MockitoExtension.class)
class PaymentAgentOrchestratorTest {

    @Mock
    private AiChatService aiChatService;

    @Mock
    private PaymentToolService paymentToolService;

    @Mock
    private KnowledgeToolService knowledgeToolService;

    @Mock
    private MemoryService memoryService;

    @Mock
    private LongTermMemoryService longTermMemoryService;

    @Test
    void runShouldProduceReActTraceForRefundFailure() {
        PaymentAgentOrchestrator orchestrator = new PaymentAgentOrchestrator(
                aiChatService,
                paymentToolService,
                knowledgeToolService,
                new InMemoryAgentStateRepository(),
                memoryService,
                longTermMemoryService,
                new AgentIntentRoutingProperties()
        );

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
        when(knowledgeToolService.searchKnowledge(any(), eq(1L))).thenReturn(new KnowledgeToolResult(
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
        when(aiChatService.call(contains("AI Enterprise Knowledge Hub Assistant"))).thenReturn("结论：渠道余额不足，充值后重新发起退款。");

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
        verify(aiChatService, never()).call(contains("intent classifier"));
    }

    @Test
    void streamShouldForwardModelDeltas() {
        PaymentAgentOrchestrator orchestrator = new PaymentAgentOrchestrator(
                aiChatService,
                paymentToolService,
                knowledgeToolService,
                new InMemoryAgentStateRepository(),
                memoryService,
                longTermMemoryService,
                new AgentIntentRoutingProperties()
        );
        when(aiChatService.call(contains("intent classifier"))).thenReturn("KNOWLEDGE_QA");
        when(knowledgeToolService.searchKnowledge(any(), eq(1L))).thenReturn(new KnowledgeToolResult("hello", List.of()));
        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            java.util.function.Consumer<String> onDelta = invocation.getArgument(1);
            onDelta.accept("hello ");
            onDelta.accept("world");
            return "hello world";
        }).when(aiChatService).stream(contains("AI Enterprise Knowledge Hub Assistant"), any());

        List<String> deltas = new ArrayList<>();
        var response = orchestrator.stream(new AgentChatRequest("你好", 1L), deltas::add);

        assertEquals("hello world", response.answer());
        assertEquals(List.of("hello ", "world"), deltas);
        verify(aiChatService).call(contains("intent classifier"));
    }
}
