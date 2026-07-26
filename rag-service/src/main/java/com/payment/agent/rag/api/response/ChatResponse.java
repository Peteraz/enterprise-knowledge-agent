package com.payment.agent.rag.api.response;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RAG answer with cited chunks.
 */
public record ChatResponse(
        String answer,
        List<KnowledgeSearchResponse.SearchHit> references
) {
}
