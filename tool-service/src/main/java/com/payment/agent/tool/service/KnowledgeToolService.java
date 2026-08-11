package com.payment.agent.tool.service;

import com.payment.agent.tool.domain.model.KnowledgeToolResult;

/**
 * 知识工具服务接口。
 */
public interface KnowledgeToolService {

    KnowledgeToolResult searchKnowledge(String keyword);

    KnowledgeToolResult searchKnowledge(String keyword, Long spaceId);
}
