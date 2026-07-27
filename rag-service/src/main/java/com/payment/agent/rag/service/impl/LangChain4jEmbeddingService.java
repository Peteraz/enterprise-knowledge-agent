package com.payment.agent.rag.service.impl;

import com.payment.agent.rag.service.EmbeddingService;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description LangChain4j Embedding 适配器，用于替换 Spring AI 的向量生成实现。
 */
@Service
@ConditionalOnProperty(prefix = "payment-agent.ai", name = "provider", havingValue = "langchain4j")
public class LangChain4jEmbeddingService implements EmbeddingService {

    private final OpenAiEmbeddingModel embeddingModel;

    public LangChain4jEmbeddingService(
            @Value("${payment-agent.ai.langchain4j.api-key:${OPENAI_API_KEY:dummy-key}}") String apiKey,
            @Value("${payment-agent.ai.langchain4j.base-url:${OPENAI_BASE_URL:https://api.openai.com/v1}}") String baseUrl,
            @Value("${payment-agent.ai.langchain4j.embedding-model:${OPENAI_EMBEDDING_MODEL:text-embedding-3-small}}") String modelName
    ) {
        this.embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .baseUrl(normalizeOpenAiCompatibleBaseUrl(baseUrl))
                .modelName(modelName)
                .build();
    }

    @Override
    public float[] embed(String text) {
        return embeddingModel.embed(text).content().vector();
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        return texts.stream()
                .map(this::embed)
                .toList();
    }

    private String normalizeOpenAiCompatibleBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "https://api.openai.com/v1";
        }
        String normalized = baseUrl.strip();
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.equals("https://api.openai.com")) {
            return normalized + "/v1";
        }
        if (normalized.contains("dashscope.aliyuncs.com/compatible-mode") && !normalized.endsWith("/v1")) {
            return normalized + "/v1";
        }
        return normalized;
    }
}
