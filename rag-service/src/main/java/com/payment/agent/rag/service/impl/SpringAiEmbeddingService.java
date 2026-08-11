package com.payment.agent.rag.service.impl;

import com.payment.agent.rag.service.EmbeddingService;
import java.util.List;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：Spring AI Embedding 适配器，是当前默认的向量生成实现。
 */
@Service
@ConditionalOnProperty(prefix = "payment-agent.ai", name = "provider", havingValue = "spring-ai", matchIfMissing = true)
public class SpringAiEmbeddingService implements EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public SpringAiEmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public float[] embed(String text) {
        return embeddingModel.embed(text);
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        return embeddingModel.embed(texts);
    }
}
