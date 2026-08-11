package com.payment.agent.memory.dto;

/**
 * 记忆消息数据传输对象。
 */
public final class MemoryMessageDto {
    private final String role;
    private final String content;
    private final String createdTime;

    @com.fasterxml.jackson.annotation.JsonCreator
    public MemoryMessageDto(
            @com.fasterxml.jackson.annotation.JsonProperty("role") String role,
            @com.fasterxml.jackson.annotation.JsonProperty("content") String content,
            @com.fasterxml.jackson.annotation.JsonProperty("createdTime") String createdTime
    ) {
        this.role = role;
        this.content = content;
        this.createdTime = createdTime;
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

    public String createdTime() {
        return createdTime;
    }

    public String getCreatedTime() {
        return createdTime;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MemoryMessageDto)) {
            return false;
        }
        MemoryMessageDto that = (MemoryMessageDto) other;
        return java.util.Objects.equals(role, that.role) && java.util.Objects.equals(content, that.content) && java.util.Objects.equals(createdTime, that.createdTime);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(role, content, createdTime);
    }

    @Override
    public String toString() {
        return "MemoryMessageDto[" + "role=" + role + ", " + "content=" + content + ", " + "createdTime=" + createdTime + ']';
    }


}
