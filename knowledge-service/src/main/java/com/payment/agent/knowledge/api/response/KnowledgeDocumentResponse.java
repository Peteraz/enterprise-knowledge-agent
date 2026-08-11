package com.payment.agent.knowledge.api.response;

import java.time.LocalDateTime;

/**
 * 知识文档响应参数。
 */
public final class KnowledgeDocumentResponse {
    private final Long id;
    private final Long spaceId;
    private final String title;
    private final String fileName;
    private final String fileType;
    private final Long fileSize;
    private final Integer chunkCount;
    private final String tags;
    private final Integer status;
    private final String errorMessage;
    private final LocalDateTime createdTime;
    private final LocalDateTime updatedTime;

    @com.fasterxml.jackson.annotation.JsonCreator
    public KnowledgeDocumentResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("id") Long id,
            @com.fasterxml.jackson.annotation.JsonProperty("spaceId") Long spaceId,
            @com.fasterxml.jackson.annotation.JsonProperty("title") String title,
            @com.fasterxml.jackson.annotation.JsonProperty("fileName") String fileName,
            @com.fasterxml.jackson.annotation.JsonProperty("fileType") String fileType,
            @com.fasterxml.jackson.annotation.JsonProperty("fileSize") Long fileSize,
            @com.fasterxml.jackson.annotation.JsonProperty("chunkCount") Integer chunkCount,
            @com.fasterxml.jackson.annotation.JsonProperty("tags") String tags,
            @com.fasterxml.jackson.annotation.JsonProperty("status") Integer status,
            @com.fasterxml.jackson.annotation.JsonProperty("errorMessage") String errorMessage,
            @com.fasterxml.jackson.annotation.JsonProperty("createdTime") LocalDateTime createdTime,
            @com.fasterxml.jackson.annotation.JsonProperty("updatedTime") LocalDateTime updatedTime
    ) {
        this.id = id;
        this.spaceId = spaceId;
        this.title = title;
        this.fileName = fileName;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.chunkCount = chunkCount;
        this.tags = tags;
        this.status = status;
        this.errorMessage = errorMessage;
        this.createdTime = createdTime;
        this.updatedTime = updatedTime;
    }

    public Long id() {
        return id;
    }

    public Long getId() {
        return id;
    }

    public Long spaceId() {
        return spaceId;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public String title() {
        return title;
    }

    public String getTitle() {
        return title;
    }

    public String fileName() {
        return fileName;
    }

    public String getFileName() {
        return fileName;
    }

    public String fileType() {
        return fileType;
    }

    public String getFileType() {
        return fileType;
    }

    public Long fileSize() {
        return fileSize;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public Integer chunkCount() {
        return chunkCount;
    }

    public Integer getChunkCount() {
        return chunkCount;
    }

    public String tags() {
        return tags;
    }

    public String getTags() {
        return tags;
    }

    public Integer status() {
        return status;
    }

    public Integer getStatus() {
        return status;
    }

    public String errorMessage() {
        return errorMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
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
        if (!(other instanceof KnowledgeDocumentResponse)) {
            return false;
        }
        KnowledgeDocumentResponse that = (KnowledgeDocumentResponse) other;
        return java.util.Objects.equals(id, that.id) && java.util.Objects.equals(spaceId, that.spaceId) && java.util.Objects.equals(title, that.title) && java.util.Objects.equals(fileName, that.fileName) && java.util.Objects.equals(fileType, that.fileType) && java.util.Objects.equals(fileSize, that.fileSize) && java.util.Objects.equals(chunkCount, that.chunkCount) && java.util.Objects.equals(tags, that.tags) && java.util.Objects.equals(status, that.status) && java.util.Objects.equals(errorMessage, that.errorMessage) && java.util.Objects.equals(createdTime, that.createdTime) && java.util.Objects.equals(updatedTime, that.updatedTime);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id, spaceId, title, fileName, fileType, fileSize, chunkCount, tags, status, errorMessage, createdTime, updatedTime);
    }

    @Override
    public String toString() {
        return "KnowledgeDocumentResponse[" + "id=" + id + ", " + "spaceId=" + spaceId + ", " + "title=" + title + ", " + "fileName=" + fileName + ", " + "fileType=" + fileType + ", " + "fileSize=" + fileSize + ", " + "chunkCount=" + chunkCount + ", " + "tags=" + tags + ", " + "status=" + status + ", " + "errorMessage=" + errorMessage + ", " + "createdTime=" + createdTime + ", " + "updatedTime=" + updatedTime + ']';
    }


}
