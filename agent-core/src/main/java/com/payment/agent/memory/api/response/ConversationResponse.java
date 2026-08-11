package com.payment.agent.memory.api.response;

import java.time.LocalDateTime;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：历史会话摘要响应。
 */
public final class ConversationResponse {
    private final String id;
    private final String userId;
    private final String title;
    private final Integer status;
    private final LocalDateTime createdTime;
    private final LocalDateTime updatedTime;

    @com.fasterxml.jackson.annotation.JsonCreator
    public ConversationResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("id") String id,
            @com.fasterxml.jackson.annotation.JsonProperty("userId") String userId,
            @com.fasterxml.jackson.annotation.JsonProperty("title") String title,
            @com.fasterxml.jackson.annotation.JsonProperty("status") Integer status,
            @com.fasterxml.jackson.annotation.JsonProperty("createdTime") LocalDateTime createdTime,
            @com.fasterxml.jackson.annotation.JsonProperty("updatedTime") LocalDateTime updatedTime
    ) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.status = status;
        this.createdTime = createdTime;
        this.updatedTime = updatedTime;
    }

    public String id() {
        return id;
    }

    public String getId() {
        return id;
    }

    public String userId() {
        return userId;
    }

    public String getUserId() {
        return userId;
    }

    public String title() {
        return title;
    }

    public String getTitle() {
        return title;
    }

    public Integer status() {
        return status;
    }

    public Integer getStatus() {
        return status;
    }

    public LocalDateTime createdTime() {
        return createdTime;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public LocalDateTime updatedTime() {
        return updatedTime;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ConversationResponse)) {
            return false;
        }
        ConversationResponse that = (ConversationResponse) other;
        return java.util.Objects.equals(id, that.id) && java.util.Objects.equals(userId, that.userId) && java.util.Objects.equals(title, that.title) && java.util.Objects.equals(status, that.status) && java.util.Objects.equals(createdTime, that.createdTime) && java.util.Objects.equals(updatedTime, that.updatedTime);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, userId, title, status, createdTime, updatedTime);
    }

    @Override
    public String toString() {
        return "ConversationResponse[" + "id=" + id + ", " + "userId=" + userId + ", " + "title=" + title + ", " + "status=" + status + ", " + "createdTime=" + createdTime + ", " + "updatedTime=" + updatedTime + ']';
    }


}
