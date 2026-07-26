package com.payment.agent.tool.domain.model;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge search tool result.
 */
public record KnowledgeToolResult(
        String keyword,
        List<KnowledgeHit> hits
) {

    public record KnowledgeHit(
            Long chunkId,
            Long documentId,
            Long spaceId,
            String title,
            String content,
            double score
    ) {
    }
}
