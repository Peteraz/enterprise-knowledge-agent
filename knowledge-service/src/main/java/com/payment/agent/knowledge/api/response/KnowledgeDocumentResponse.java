package com.payment.agent.knowledge.api.response;

import java.time.LocalDateTime;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document response for management UI.
 */
public record KnowledgeDocumentResponse(
        Long id,
        Long spaceId,
        String title,
        String fileName,
        String fileType,
        Long fileSize,
        Integer chunkCount,
        String tags,
        Integer status,
        String errorMessage,
        LocalDateTime createdTime,
        LocalDateTime updatedTime
) {
}
