package com.payment.agent.common.ai;

import java.util.function.Consumer;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description 大模型聊天能力抽象，用于隔离 Spring AI、LangChain4j 等具体框架。
 */
public interface AiChatService {

    /**
     * 同步生成模型回答。
     *
     * @param prompt 完整提示词
     * @return 模型生成的文本
     */
    String call(String prompt);

    /**
     * 流式生成模型回答；不支持流式的实现会退化为一次性回调完整回答。
     *
     * @param prompt 完整提示词
     * @param onDelta 增量文本回调
     * @return 完整回答文本
     */
    default String stream(String prompt, Consumer<String> onDelta) {
        String answer = call(prompt);
        if (answer != null && !answer.isBlank()) {
            onDelta.accept(answer);
        }
        return answer;
    }
}
