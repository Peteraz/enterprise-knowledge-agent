package com.payment.agent.knowledge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 知识上传配置属性。
 */
@Component
@ConfigurationProperties(prefix = "payment-agent.knowledge.upload")
public class KnowledgeUploadProperties {

    private long maxFileSizeBytes = 10L * 1024 * 1024;
    private int maxFileNameLength = 128;
    private int maxExtractedTextCharacters = 200_000;
    private int maxChunkCount = 500;
    private int maxTagCount = 20;
    private int maxTagLength = 32;
    private int maxZipEntries = 1_000;
    private long maxZipUncompressedBytes = 50L * 1024 * 1024;

    public long getMaxFileSizeBytes() { return maxFileSizeBytes; }
    public void setMaxFileSizeBytes(long maxFileSizeBytes) { this.maxFileSizeBytes = maxFileSizeBytes; }
    public int getMaxFileNameLength() { return maxFileNameLength; }
    public void setMaxFileNameLength(int maxFileNameLength) { this.maxFileNameLength = maxFileNameLength; }
    public int getMaxExtractedTextCharacters() { return maxExtractedTextCharacters; }
    public void setMaxExtractedTextCharacters(int maxExtractedTextCharacters) { this.maxExtractedTextCharacters = maxExtractedTextCharacters; }
    public int getMaxChunkCount() { return maxChunkCount; }
    public void setMaxChunkCount(int maxChunkCount) { this.maxChunkCount = maxChunkCount; }
    public int getMaxTagCount() { return maxTagCount; }
    public void setMaxTagCount(int maxTagCount) { this.maxTagCount = maxTagCount; }
    public int getMaxTagLength() { return maxTagLength; }
    public void setMaxTagLength(int maxTagLength) { this.maxTagLength = maxTagLength; }
    public int getMaxZipEntries() { return maxZipEntries; }
    public void setMaxZipEntries(int maxZipEntries) { this.maxZipEntries = maxZipEntries; }
    public long getMaxZipUncompressedBytes() { return maxZipUncompressedBytes; }
    public void setMaxZipUncompressedBytes(long maxZipUncompressedBytes) { this.maxZipUncompressedBytes = maxZipUncompressedBytes; }
}
