package com.payment.agent.rag.domain.model;

import java.util.List;

/**
 * 向量文档数据模型。
 */
public class VectorDocument {

    private final Long chunkId;
    private final Long documentId;
    private final Long spaceId;
    private final String title;
    private final String content;
    private final String docType;
    private final List<String> tags;
    private final float[] vector;

    public VectorDocument(Long chunkId, Long documentId, Long spaceId, String title, String content,
                          String docType, List<String> tags, float[] vector) {
        this.chunkId = chunkId;
        this.documentId = documentId;
        this.spaceId = spaceId;
        this.title = title;
        this.content = content;
        this.docType = docType;
        this.tags = tags == null ? List.of() : List.copyOf(tags);
        this.vector = vector == null ? null : vector.clone();
    }

    public Long getChunkId() { return chunkId; }
    public Long getDocumentId() { return documentId; }
    public Long getSpaceId() { return spaceId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getDocType() { return docType; }
    public List<String> getTags() { return tags; }
    public float[] getVector() { return vector == null ? null : vector.clone(); }
}
