package com.payment.agent.knowledge.api.response;

import java.time.LocalDateTime;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document chunk response for management UI.
 */
public record KnowledgeDocumentChunkResponse(
        Long id,
        Long documentId,
        Long spaceId,
        Integer chunkIndex,
        String content,
        Integer tokenEstimate,
        Integer status,
        LocalDateTime createdTime
) {
}
