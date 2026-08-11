package com.payment.agent.rag.service.impl;

import com.payment.agent.common.ai.AiCallExecutor;
import com.payment.agent.common.ai.AiChatService;
import com.payment.agent.common.ai.AiExecutionProperties;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * LangChain4j 聊天模型适配器，用于在不改变业务链路的前提下切换模型框架。
 */
@Service
@ConditionalOnProperty(prefix = "payment-agent.ai", name = "provider", havingValue = "langchain4j")
public class LangChain4jChatService implements AiChatService {

    private final OpenAiChatModel chatModel;
    private final OpenAiStreamingChatModel streamingChatModel;
    private final AiCallExecutor aiCallExecutor;

    public LangChain4jChatService(
            @Value("${payment-agent.ai.langchain4j.api-key:${OPENAI_API_KEY:dummy-key}}") String apiKey,
            @Value("${payment-agent.ai.langchain4j.base-url:${OPENAI_BASE_URL:https://api.openai.com/v1}}") String baseUrl,
            @Value("${payment-agent.ai.langchain4j.chat-model:${OPENAI_CHAT_MODEL:gpt-4o-mini}}") String modelName,
            @Value("${payment-agent.ai.langchain4j.temperature:0.7}") Double temperature,
            AiCallExecutor aiCallExecutor,
            AiExecutionProperties executionProperties
    ) {
        this.chatModel = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(normalizeOpenAiCompatibleBaseUrl(baseUrl))
                .modelName(modelName)
                .temperature(temperature)
                .timeout(executionProperties.getCallTimeout())
                .build();
        this.streamingChatModel = OpenAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(normalizeOpenAiCompatibleBaseUrl(baseUrl))
                .modelName(modelName)
                .temperature(temperature)
                .timeout(executionProperties.getCallTimeout())
                .build();
        this.aiCallExecutor = aiCallExecutor;
    }

    @Override
    public String call(String prompt) {
        return aiCallExecutor.execute(() -> chatModel.chat(prompt));
    }

    @Override
    public String stream(String prompt, Consumer<String> onDelta) {
        Objects.requireNonNull(onDelta, "onDelta 不能为空");
        return aiCallExecutor.execute(() -> streamInternal(prompt, onDelta));
    }

    private String streamInternal(String prompt, Consumer<String> onDelta) {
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
        try {
            return completed.get();
        } catch (InterruptedException exception) {
            completed.cancel(true);
            Thread.currentThread().interrupt();
            throw new IllegalStateException("AI 流式调用已取消", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("AI 流式调用失败", exception.getCause());
        }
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
