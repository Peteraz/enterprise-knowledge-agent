package com.payment.agent.rag.domain.model;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Search result returned by vector retrieval.
 */
public record RagSearchResult(
        Long chunkId,
        Long documentId,
        Long spaceId,
        String title,
        String content,
        String docType,
        double score
) {
}
