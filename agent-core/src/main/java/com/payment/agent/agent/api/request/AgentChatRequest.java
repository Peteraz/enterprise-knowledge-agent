package com.payment.agent.agent.api.request;

import jakarta.validation.constraints.NotBlank;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Agent chat request.
 */
public record AgentChatRequest(
        @NotBlank
        String message,

        Long spaceId,

        Long conversationId
) {

    public AgentChatRequest(String message, Long spaceId) {
        this(message, spaceId, null);
    }
}
