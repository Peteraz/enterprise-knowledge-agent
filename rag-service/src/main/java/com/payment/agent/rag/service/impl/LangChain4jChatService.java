package com.payment.agent.rag.service.impl;

import com.payment.agent.common.ai.AiChatService;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description LangChain4j 聊天模型适配器，用于在不改业务链路的前提下切换模型框架。
 */
@Service
@ConditionalOnProperty(prefix = "payment-agent.ai", name = "provider", havingValue = "langchain4j")
public class LangChain4jChatService implements AiChatService {

    private final OpenAiChatModel chatModel;
    private final OpenAiStreamingChatModel streamingChatModel;

    public LangChain4jChatService(
            @Value("${payment-agent.ai.langchain4j.api-key:${OPENAI_API_KEY:dummy-key}}") String apiKey,
            @Value("${payment-agent.ai.langchain4j.base-url:${OPENAI_BASE_URL:https://api.openai.com/v1}}") String baseUrl,
            @Value("${payment-agent.ai.langchain4j.chat-model:${OPENAI_CHAT_MODEL:gpt-4o-mini}}") String modelName,
            @Value("${payment-agent.ai.langchain4j.temperature:0.7}") Double temperature
    ) {
        this.chatModel = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(normalizeOpenAiCompatibleBaseUrl(baseUrl))
                .modelName(modelName)
                .temperature(temperature)
                .build();
        this.streamingChatModel = OpenAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(normalizeOpenAiCompatibleBaseUrl(baseUrl))
                .modelName(modelName)
                .temperature(temperature)
                .build();
    }

    @Override
    public String call(String prompt) {
        return chatModel.chat(prompt);
    }

    @Override
    public String stream(String prompt, Consumer<String> onDelta) {
        Objects.requireNonNull(onDelta, "onDelta is required");
        StringBuilder answer = new StringBuilder();
        CompletableFuture<String> completed = new CompletableFuture<>();
        streamingChatModel.chat(prompt, new StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String partialResponse) {
                if (partialResponse != null && !partialResponse.isBlank()) {
                    answer.append(partialResponse);
                    onDelta.accept(partialResponse);
                }
            }

            @Override
            public void onCompleteResponse(ChatResponse response) {
                completed.complete(answer.toString());
            }

            @Override
            public void onError(Throwable error) {
                completed.completeExceptionally(error);
            }
        });
        return completed.join();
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
