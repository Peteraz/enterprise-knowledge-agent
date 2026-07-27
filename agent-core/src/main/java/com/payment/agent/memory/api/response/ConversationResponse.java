package com.payment.agent.memory.api.response;

import java.time.LocalDateTime;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 历史会话摘要响应。
 */
public record ConversationResponse(
        String id,
        String userId,
        String title,
        Integer status,
        LocalDateTime createdTime,
        LocalDateTime updatedTime
) {
}
