package com.payment.agent.rag.domain.model;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Chunk document prepared for vector indexing.
 */
public record VectorDocument(
        Long chunkId,
        Long documentId,
        Long spaceId,
        String title,
        String content,
        String docType,
        List<String> tags,
        float[] vector
) {
}
