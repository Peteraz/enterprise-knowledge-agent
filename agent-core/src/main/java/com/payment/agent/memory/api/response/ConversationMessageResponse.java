package com.payment.agent.memory.api.response;

import java.time.LocalDateTime;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：历史会话消息响应。
 */
public final class ConversationMessageResponse {
    private final String id;
    private final String conversationId;
    private final String role;
    private final String content;
    private final Integer tokenCount;
    private final LocalDateTime createdTime;

    @com.fasterxml.jackson.annotation.JsonCreator
    public ConversationMessageResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("id") String id,
            @com.fasterxml.jackson.annotation.JsonProperty("conversationId") String conversationId,
            @com.fasterxml.jackson.annotation.JsonProperty("role") String role,
            @com.fasterxml.jackson.annotation.JsonProperty("content") String content,
            @com.fasterxml.jackson.annotation.JsonProperty("tokenCount") Integer tokenCount,
            @com.fasterxml.jackson.annotation.JsonProperty("createdTime") LocalDateTime createdTime
    ) {
        this.id = id;
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.tokenCount = tokenCount;
        this.createdTime = createdTime;
    }

    public String id() {
        return id;
    }

    public String getId() {
        return id;
    }

    public String conversationId() {
        return conversationId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String role() {
        return role;
    }

    public String getRole() {
        return role;
    }

    public String content() {
        return content;
    }

    public String getContent() {
        return content;
    }

    public Integer tokenCount() {
        return tokenCount;
    }

    public Integer getTokenCount() {
        return tokenCount;
    }

    public LocalDateTime createdTime() {
        return createdTime;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ConversationMessageResponse)) {
            return false;
        }
        ConversationMessageResponse that = (ConversationMessageResponse) other;
        return java.util.Objects.equals(id, that.id) && java.util.Objects.equals(conversationId, that.conversationId) && java.util.Objects.equals(role, that.role) && java.util.Objects.equals(content, that.content) && java.util.Objects.equals(tokenCount, that.tokenCount) && java.util.Objects.equals(createdTime, that.createdTime);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, conversationId, role, content, tokenCount, createdTime);
    }

    @Override
    public String toString() {
        return "ConversationMessageResponse[" + "id=" + id + ", " + "conversationId=" + conversationId + ", " + "role=" + role + ", " + "content=" + content + ", " + "tokenCount=" + tokenCount + ", " + "createdTime=" + createdTime + ']';
    }


}
