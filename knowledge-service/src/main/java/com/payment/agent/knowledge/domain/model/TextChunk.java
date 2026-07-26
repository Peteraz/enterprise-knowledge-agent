package com.payment.agent.knowledge.domain.model;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Clean text chunk before persistence and embedding.
 */
public record TextChunk(Integer index, String content, Integer tokenEstimate) {
}
