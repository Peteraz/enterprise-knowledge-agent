package com.payment.agent.mcp.config;

import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Registers existing enterprise assistant tools as MCP tool callbacks.
 */
@Configuration
public class McpToolRegistrationConfig {

    @Bean
    public ToolCallbackProvider paymentToolCallbackProvider(
            PaymentToolService paymentToolService,
            KnowledgeToolService knowledgeToolService
    ) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(paymentToolService, knowledgeToolService)
                .build();
    }
}
