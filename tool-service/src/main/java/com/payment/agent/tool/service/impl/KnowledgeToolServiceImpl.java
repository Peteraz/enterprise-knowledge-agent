package com.payment.agent.tool.service.impl;

import com.payment.agent.rag.api.request.KnowledgeSearchRequest;
import com.payment.agent.rag.service.RagService;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.service.KnowledgeToolService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge search tool backed by RAG vector retrieval.
 */
@Service
public class KnowledgeToolServiceImpl implements KnowledgeToolService {

    private static final long DEFAULT_SPACE_ID = 1L;
    private static final int DEFAULT_TOP_K = 5;

    private final RagService ragService;

    public KnowledgeToolServiceImpl(RagService ragService) {
        this.ragService = ragService;
    }

    @Override
    @Tool(name = "searchKnowledge", description = "Search payment knowledge base SOP by keyword or natural language query.")
    public KnowledgeToolResult searchKnowledge(
            @ToolParam(description = "Keyword or question for knowledge retrieval") String keyword
    ) {
        return searchKnowledge(keyword, DEFAULT_SPACE_ID);
    }

    @Override
    public KnowledgeToolResult searchKnowledge(String keyword, Long spaceId) {
        Long resolvedSpaceId = spaceId == null ? DEFAULT_SPACE_ID : spaceId;
        var response = ragService.search(new KnowledgeSearchRequest(keyword, resolvedSpaceId, DEFAULT_TOP_K));
        return new KnowledgeToolResult(
                keyword,
                response.hits().stream()
                        .map(hit -> new KnowledgeToolResult.KnowledgeHit(
                                hit.chunkId(),
                                hit.documentId(),
                                hit.spaceId(),
                                hit.title(),
                                hit.content(),
                                hit.score()
                        ))
                        .toList()
        );
    }
}
