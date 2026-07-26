package com.payment.agent.agent.domain.model;

import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Runtime context collected by tools and RAG.
 */
public record AgentContext(
        String orderNo,
        OrderToolResult order,
        ErrorCodeToolResult errorCode,
        List<KnowledgeToolResult.KnowledgeHit> sopReferences
) {
}
