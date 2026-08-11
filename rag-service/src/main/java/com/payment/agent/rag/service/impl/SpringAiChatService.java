package com.payment.agent.rag.service.impl;

import com.payment.agent.common.ai.AiCallExecutor;
import com.payment.agent.common.ai.AiChatService;
import java.util.Objects;
import java.util.function.Consumer;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Spring AI 聊天模型适配器，默认使用 Spring AI 实现大模型调用。
 */
@Service
@ConditionalOnProperty(prefix = "payment-agent.ai", name = "provider", havingValue = "spring-ai", matchIfMissing = true)
public class SpringAiChatService implements AiChatService {

    private final ChatModel chatModel;
    private final AiCallExecutor aiCallExecutor;

    public SpringAiChatService(ChatModel chatModel, AiCallExecutor aiCallExecutor) {
        this.chatModel = chatModel;
        this.aiCallExecutor = aiCallExecutor;
    }

    @Override
    public String call(String prompt) {
        // 业务层只依赖 AiChatService，切换模型框架时无需修改编排逻辑。
        return aiCallExecutor.execute(() -> chatModel.call(prompt));
    }

    @Override
    public String stream(String prompt, Consumer<String> onDelta) {
        Objects.requireNonNull(onDelta, "onDelta 不能为空");
        return aiCallExecutor.execute(() -> {
            StringBuilder answer = new StringBuilder();
            chatModel.stream(prompt)
                    .filter(StringUtils::hasText)
                    .doOnNext(delta -> {
                        answer.append(delta);
                        onDelta.accept(delta);
                    })
                    .blockLast();
            return answer.toString();
        });
    }
}
