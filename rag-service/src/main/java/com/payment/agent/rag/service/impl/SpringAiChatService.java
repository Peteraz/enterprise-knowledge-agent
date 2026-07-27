package com.payment.agent.rag.service.impl;

import com.payment.agent.common.ai.AiChatService;
import java.util.Objects;
import java.util.function.Consumer;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description Spring AI 聊天模型适配器，是当前默认的大模型调用实现。
 */
@Service
@ConditionalOnProperty(prefix = "payment-agent.ai", name = "provider", havingValue = "spring-ai", matchIfMissing = true)
public class SpringAiChatService implements AiChatService {

    private final ChatModel chatModel;

    public SpringAiChatService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public String call(String prompt) {
        // 业务层只依赖 AiChatService，后续替换 LangChain4j 时只需要新增另一个适配器实现。
        return chatModel.call(prompt);
    }

    @Override
    public String stream(String prompt, Consumer<String> onDelta) {
        Objects.requireNonNull(onDelta, "onDelta is required");
        StringBuilder answer = new StringBuilder();
        chatModel.stream(prompt)
                .filter(StringUtils::hasText)
                .doOnNext(delta -> {
                    answer.append(delta);
                    onDelta.accept(delta);
                })
                .blockLast();
        return answer.toString();
    }
}
