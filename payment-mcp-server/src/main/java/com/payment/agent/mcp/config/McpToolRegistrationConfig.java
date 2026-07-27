package com.payment.agent.mcp.config;

import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description MCP 工具注册配置，将现有企业助手工具暴露给外部 MCP Client。
 */
@Configuration
public class McpToolRegistrationConfig {

    @Bean
    public ToolCallbackProvider paymentToolCallbackProvider(
            PaymentToolService paymentToolService,
            KnowledgeToolService knowledgeToolService
    ) {
        // MCP Server 只做协议暴露，不重新实现工具逻辑，避免与 Agent 内部工具能力产生两套行为。
        return MethodToolCallbackProvider.builder()
                .toolObjects(paymentToolService, knowledgeToolService)
                .build();
    }
}
