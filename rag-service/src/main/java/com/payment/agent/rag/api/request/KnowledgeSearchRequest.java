package com.payment.agent.rag.api.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge vector search request.
 */
public record KnowledgeSearchRequest(
        @NotBlank
        String query,

        Long spaceId,

        @Min(1)
        @Max(20)
        Integer topK
) {
}
