package com.payment.agent.rag.api.response;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge vector search response.
 */
public record KnowledgeSearchResponse(List<SearchHit> hits) {

    public record SearchHit(
            Long chunkId,
            Long documentId,
            Long spaceId,
            String title,
            String content,
            String docType,
            double score
    ) {
    }
}
