package com.payment.agent.mcp.config;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.payment.agent.mcp.tool.McpToolFacade;
import com.payment.agent.rag.service.RagService;
import com.payment.agent.tool.mapper.ToolErrorCodeMapper;
import com.payment.agent.tool.mapper.ToolOrderMapper;
import com.payment.agent.tool.service.impl.KnowledgeToolServiceImpl;
import com.payment.agent.tool.service.impl.PaymentToolServiceImpl;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * MCP 工具注册配置单元测试。
 */
class McpToolRegistrationConfigTest {

    @Test
    void paymentToolCallbackProviderShouldExposePaymentTools() {
        McpToolRegistrationConfig config = new McpToolRegistrationConfig();

        var provider = config.paymentToolCallbackProvider(new McpToolFacade(
                new PaymentToolServiceImpl(mock(ToolOrderMapper.class), mock(ToolErrorCodeMapper.class)),
                new KnowledgeToolServiceImpl(mock(RagService.class))
        ));

        Set<String> toolNames = Arrays.stream(provider.getToolCallbacks())
                .map(callback -> callback.getToolDefinition().name())
                .collect(Collectors.toSet());

        assertTrue(toolNames.contains("queryOrder"));
        assertTrue(toolNames.contains("queryErrorCode"));
        assertTrue(toolNames.contains("searchKnowledge"));
    }
}
