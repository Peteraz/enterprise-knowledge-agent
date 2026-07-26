package com.payment.agent.rag.service;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Embedding abstraction used by indexing and retrieval.
 */
public interface EmbeddingService {

    float[] embed(String text);

    List<float[]> embedBatch(List<String> texts);
}
