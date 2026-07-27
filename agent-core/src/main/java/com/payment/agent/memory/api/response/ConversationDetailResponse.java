package com.payment.agent.memory.api.response;

import java.util.List;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 历史会话详情响应。
 */
public record ConversationDetailResponse(
        ConversationResponse conversation,
        List<ConversationMessageResponse> messages
) {
}
