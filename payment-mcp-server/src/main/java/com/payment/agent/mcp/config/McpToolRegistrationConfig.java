package com.payment.agent.mcp.config;

import com.payment.agent.mcp.tool.McpToolFacade;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolRegistrationConfig {

    @Bean
    public ToolCallbackProvider paymentToolCallbackProvider(McpToolFacade mcpToolFacade) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(mcpToolFacade)
                .build();
    }
}
