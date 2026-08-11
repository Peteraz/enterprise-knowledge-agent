package com.payment.agent.rag.service;

import java.util.List;

/**
 * 向量生成服务接口。
 */
public interface EmbeddingService {

    float[] embed(String text);

    List<float[]> embedBatch(List<String> texts);
}
