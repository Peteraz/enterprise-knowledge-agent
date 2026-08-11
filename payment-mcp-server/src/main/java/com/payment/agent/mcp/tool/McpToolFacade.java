package com.payment.agent.mcp.tool;

import com.payment.agent.mcp.security.McpApiKeyAuthenticationFilter;
import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class McpToolFacade {

    private final PaymentToolService paymentToolService;
    private final KnowledgeToolService knowledgeToolService;

    public McpToolFacade(PaymentToolService paymentToolService, KnowledgeToolService knowledgeToolService) {
        this.paymentToolService = paymentToolService;
        this.knowledgeToolService = knowledgeToolService;
    }

    @Tool(name = "queryOrder", description = "Query order status, payment channel and refund status by order number.")
    public OrderToolResult queryOrder(@ToolParam(description = "Payment order number") String orderNo) {
        requireScope(McpApiKeyAuthenticationFilter.ORDER_READ_SCOPE);
        return paymentToolService.queryOrder(orderNo);
    }

    @Tool(name = "queryErrorCode", description = "Query payment error code meaning and handling suggestion.")
    public ErrorCodeToolResult queryErrorCode(@ToolParam(description = "Payment channel error code") String code) {
        requireScope(McpApiKeyAuthenticationFilter.ORDER_READ_SCOPE);
        return paymentToolService.queryErrorCode(code);
    }

    @Tool(name = "searchKnowledge", description = "Search payment knowledge base SOP by keyword or natural language query.")
    public KnowledgeToolResult searchKnowledge(@ToolParam(description = "Keyword or question for knowledge retrieval") String keyword) {
        requireScope(McpApiKeyAuthenticationFilter.KNOWLEDGE_READ_SCOPE);
        return knowledgeToolService.searchKnowledge(keyword);
    }

    private void requireScope(String requiredScope) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean granted = authentication != null && authentication.isAuthenticated()
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> requiredScope.equals(authority.getAuthority()));
        if (!granted) {
            throw new AccessDeniedException("MCP client does not have required scope");
        }
    }
}
