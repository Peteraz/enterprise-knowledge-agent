package com.payment.agent.knowledge.api.response;

import java.time.LocalDateTime;

/**
 * 知识文档分块响应参数。
 */
public final class KnowledgeDocumentChunkResponse {
    private final Long id;
    private final Long documentId;
    private final Long spaceId;
    private final Integer chunkIndex;
    private final String content;
    private final Integer tokenEstimate;
    private final Integer status;
    private final LocalDateTime createdTime;

    @com.fasterxml.jackson.annotation.JsonCreator
    public KnowledgeDocumentChunkResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("id") Long id,
            @com.fasterxml.jackson.annotation.JsonProperty("documentId") Long documentId,
            @com.fasterxml.jackson.annotation.JsonProperty("spaceId") Long spaceId,
            @com.fasterxml.jackson.annotation.JsonProperty("chunkIndex") Integer chunkIndex,
            @com.fasterxml.jackson.annotation.JsonProperty("content") String content,
            @com.fasterxml.jackson.annotation.JsonProperty("tokenEstimate") Integer tokenEstimate,
            @com.fasterxml.jackson.annotation.JsonProperty("status") Integer status,
            @com.fasterxml.jackson.annotation.JsonProperty("createdTime") LocalDateTime createdTime
    ) {
        this.id = id;
        this.documentId = documentId;
        this.spaceId = spaceId;
        this.chunkIndex = chunkIndex;
        this.content = content;
        this.tokenEstimate = tokenEstimate;
        this.status = status;
        this.createdTime = createdTime;
    }

    public Long id() {
        return id;
    }

    public Long getId() {
        return id;
    }

    public Long documentId() {
        return documentId;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public Long spaceId() {
        return spaceId;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public Integer chunkIndex() {
        return chunkIndex;
    }

    public Integer getChunkIndex() {
        return chunkIndex;
    }

    public String content() {
        return content;
    }

    public String getContent() {
        return content;
    }

    public Integer tokenEstimate() {
        return tokenEstimate;
    }

    public Integer getTokenEstimate() {
        return tokenEstimate;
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

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof KnowledgeDocumentChunkResponse)) {
            return false;
        }
        KnowledgeDocumentChunkResponse that = (KnowledgeDocumentChunkResponse) other;
        return java.util.Objects.equals(id, that.id) && java.util.Objects.equals(documentId, that.documentId) && java.util.Objects.equals(spaceId, that.spaceId) && java.util.Objects.equals(chunkIndex, that.chunkIndex) && java.util.Objects.equals(content, that.content) && java.util.Objects.equals(tokenEstimate, that.tokenEstimate) && java.util.Objects.equals(status, that.status) && java.util.Objects.equals(createdTime, that.createdTime);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, documentId, spaceId, chunkIndex, content, tokenEstimate, status, createdTime);
    }

    @Override
    public String toString() {
        return "KnowledgeDocumentChunkResponse[" + "id=" + id + ", " + "documentId=" + documentId + ", " + "spaceId=" + spaceId + ", " + "chunkIndex=" + chunkIndex + ", " + "content=" + content + ", " + "tokenEstimate=" + tokenEstimate + ", " + "status=" + status + ", " + "createdTime=" + createdTime + ']';
    }


}
