package com.payment.agent.tool.service;

import com.payment.agent.tool.domain.model.KnowledgeToolResult;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge search tool available to Agent and MCP.
 */
public interface KnowledgeToolService {

    KnowledgeToolResult searchKnowledge(String keyword);

    KnowledgeToolResult searchKnowledge(String keyword, Long spaceId);
}
