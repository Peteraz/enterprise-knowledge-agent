package com.payment.agent.knowledge.api.response;

import java.time.LocalDateTime;

/**
 * 知识空间响应对象，用于前端选择当前知识库范围。
 */
public final class KnowledgeSpaceResponse {
    private final String id;
    private final String spaceName;
    private final String description;
    private final Integer status;
    private final LocalDateTime createdTime;
    private final LocalDateTime updatedTime;

    @com.fasterxml.jackson.annotation.JsonCreator
    public KnowledgeSpaceResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("id") String id,
            @com.fasterxml.jackson.annotation.JsonProperty("spaceName") String spaceName,
            @com.fasterxml.jackson.annotation.JsonProperty("description") String description,
            @com.fasterxml.jackson.annotation.JsonProperty("status") Integer status,
            @com.fasterxml.jackson.annotation.JsonProperty("createdTime") LocalDateTime createdTime,
            @com.fasterxml.jackson.annotation.JsonProperty("updatedTime") LocalDateTime updatedTime
    ) {
        this.id = id;
        this.spaceName = spaceName;
        this.description = description;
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

    public String spaceName() {
        return spaceName;
    }

    public String getSpaceName() {
        return spaceName;
    }

    public String description() {
        return description;
    }

    public String getDescription() {
        return description;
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
        if (!(other instanceof KnowledgeSpaceResponse)) {
            return false;
        }
        KnowledgeSpaceResponse that = (KnowledgeSpaceResponse) other;
        return java.util.Objects.equals(id, that.id) && java.util.Objects.equals(spaceName, that.spaceName) && java.util.Objects.equals(description, that.description) && java.util.Objects.equals(status, that.status) && java.util.Objects.equals(createdTime, that.createdTime) && java.util.Objects.equals(updatedTime, that.updatedTime);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, spaceName, description, status, createdTime, updatedTime);
    }

    @Override
    public String toString() {
        return "KnowledgeSpaceResponse[" + "id=" + id + ", " + "spaceName=" + spaceName + ", " + "description=" + description + ", " + "status=" + status + ", " + "createdTime=" + createdTime + ", " + "updatedTime=" + updatedTime + ']';
    }


}
