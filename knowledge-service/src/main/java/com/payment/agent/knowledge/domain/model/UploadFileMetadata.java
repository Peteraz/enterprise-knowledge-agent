package com.payment.agent.knowledge.domain.model;

/**
 * 上传文件元数据模型。
 */
public class UploadFileMetadata {

    private final String fileName;
    private final String fileType;

    public UploadFileMetadata(String fileName, String fileType) {
        this.fileName = fileName;
        this.fileType = fileType;
    }

    public String getFileName() { return fileName; }
    public String getFileType() { return fileType; }
}
