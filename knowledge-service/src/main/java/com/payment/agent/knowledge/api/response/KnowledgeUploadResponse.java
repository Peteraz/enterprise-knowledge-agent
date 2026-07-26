package com.payment.agent.knowledge.api.response;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge upload response.
 */
public record KnowledgeUploadResponse(
        Long documentId,
        Long spaceId,
        String fileName,
        String fileType,
        Integer chunkCount,
        Integer status
) {
}
