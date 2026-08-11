package com.payment.agent.agent.api.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 智能体聊天请求参数。
 */
@Data
public class AgentChatRequest {

    @NotBlank
    private String message;

    private Long spaceId;
    private Long conversationId;

    public AgentChatRequest() {
    }

    public AgentChatRequest(String message, Long spaceId) {
        this(message, spaceId, null);
    }

    public AgentChatRequest(String message, Long spaceId, Long conversationId) {
        this.message = message;
        this.spaceId = spaceId;
        this.conversationId = conversationId;
    }
}
