package com.payment.agent.knowledge.api.response;

import lombok.Data;

/**
 * 知识上传响应参数。
 */
@Data
public class KnowledgeUploadResponse {

    private final Long documentId;
    private final Long spaceId;
    private final String fileName;
    private final String fileType;
    private final Integer chunkCount;
    private final Integer status;

    public KnowledgeUploadResponse(Long documentId, Long spaceId, String fileName, String fileType,
                                   Integer chunkCount, Integer status) {
        this.documentId = documentId;
        this.spaceId = spaceId;
        this.fileName = fileName;
        this.fileType = fileType;
        this.chunkCount = chunkCount;
        this.status = status;
    }

    public Long getDocumentId() { return documentId; }
    public Long getSpaceId() { return spaceId; }
    public String getFileName() { return fileName; }
    public String getFileType() { return fileType; }
    public Integer getChunkCount() { return chunkCount; }
    public Integer getStatus() { return status; }
}
