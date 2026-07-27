package com.payment.agent.memory.api.response;

import java.time.LocalDateTime;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 历史会话消息响应。
 */
public record ConversationMessageResponse(
        String id,
        String conversationId,
        String role,
        String content,
        Integer tokenCount,
        LocalDateTime createdTime
) {
}
