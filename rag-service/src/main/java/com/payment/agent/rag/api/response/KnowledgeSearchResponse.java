package com.payment.agent.rag.api.response;

import java.util.List;

/**
 * 知识检索响应参数。
 */
public final class KnowledgeSearchResponse {
    private final List<SearchHit> hits;

    @com.fasterxml.jackson.annotation.JsonCreator
    public KnowledgeSearchResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("hits") List<SearchHit> hits
    ) {
        this.hits = hits;
    }

    public List<SearchHit> hits() {
        return hits;
    }

    public List<SearchHit> getHits() {
        return hits;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof KnowledgeSearchResponse)) {
            return false;
        }
        KnowledgeSearchResponse that = (KnowledgeSearchResponse) other;
        return java.util.Objects.equals(hits, that.hits);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(hits);
    }

    @Override
    public String toString() {
        return "KnowledgeSearchResponse[" + "hits=" + hits + ']';
    }


    public static final class SearchHit {
    private final Long chunkId;
    private final Long documentId;
    private final Long spaceId;
    private final String title;
    private final String content;
    private final String docType;
    private final double score;

    @com.fasterxml.jackson.annotation.JsonCreator
    public SearchHit(
            @com.fasterxml.jackson.annotation.JsonProperty("chunkId") Long chunkId,
            @com.fasterxml.jackson.annotation.JsonProperty("documentId") Long documentId,
            @com.fasterxml.jackson.annotation.JsonProperty("spaceId") Long spaceId,
            @com.fasterxml.jackson.annotation.JsonProperty("title") String title,
            @com.fasterxml.jackson.annotation.JsonProperty("content") String content,
            @com.fasterxml.jackson.annotation.JsonProperty("docType") String docType,
            @com.fasterxml.jackson.annotation.JsonProperty("score") double score
    ) {
        this.chunkId = chunkId;
        this.documentId = documentId;
        this.spaceId = spaceId;
        this.title = title;
        this.content = content;
        this.docType = docType;
        this.score = score;
    }

    public Long chunkId() {
        return chunkId;
    }

    public Long getChunkId() {
        return chunkId;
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

    public String title() {
        return title;
    }

    public String getTitle() {
        return title;
    }

    public String content() {
        return content;
    }

    public String getContent() {
        return content;
    }

    public String docType() {
        return docType;
    }

    public String getDocType() {
        return docType;
    }

    public double score() {
        return score;
    }

    public double getScore() {
        return score;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SearchHit)) {
            return false;
        }
        SearchHit that = (SearchHit) other;
        return java.util.Objects.equals(chunkId, that.chunkId) && java.util.Objects.equals(documentId, that.documentId) && java.util.Objects.equals(spaceId, that.spaceId) && java.util.Objects.equals(title, that.title) && java.util.Objects.equals(content, that.content) && java.util.Objects.equals(docType, that.docType) && Double.compare(score, that.score) == 0;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(chunkId, documentId, spaceId, title, content, docType, score);
    }

    @Override
    public String toString() {
        return "SearchHit[" + "chunkId=" + chunkId + ", " + "documentId=" + documentId + ", " + "spaceId=" + spaceId + ", " + "title=" + title + ", " + "content=" + content + ", " + "docType=" + docType + ", " + "score=" + score + ']';
    }


}

}
