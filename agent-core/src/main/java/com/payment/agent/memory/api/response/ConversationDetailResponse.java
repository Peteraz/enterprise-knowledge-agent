package com.payment.agent.memory.api.response;

import java.util.List;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：历史会话详情响应。
 */
public final class ConversationDetailResponse {
    private final ConversationResponse conversation;
    private final List<ConversationMessageResponse> messages;

    @com.fasterxml.jackson.annotation.JsonCreator
    public ConversationDetailResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("conversation") ConversationResponse conversation,
            @com.fasterxml.jackson.annotation.JsonProperty("messages") List<ConversationMessageResponse> messages
    ) {
        this.conversation = conversation;
        this.messages = messages;
    }

    public ConversationResponse conversation() {
        return conversation;
    }

    public ConversationResponse getConversation() {
        return conversation;
    }

    public List<ConversationMessageResponse> messages() {
        return messages;
    }

    public List<ConversationMessageResponse> getMessages() {
        return messages;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ConversationDetailResponse)) {
            return false;
        }
        ConversationDetailResponse that = (ConversationDetailResponse) other;
        return java.util.Objects.equals(conversation, that.conversation) && java.util.Objects.equals(messages, that.messages);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(conversation, messages);
    }

    @Override
    public String toString() {
        return "ConversationDetailResponse[" + "conversation=" + conversation + ", " + "messages=" + messages + ']';
    }


}
