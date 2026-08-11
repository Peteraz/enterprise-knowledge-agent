package com.payment.agent.tool.domain.model;

import java.util.List;

/**
 * 知识工具结果数据模型。
 */
public final class KnowledgeToolResult {
    private final String keyword;
    private final List<KnowledgeHit> hits;

    @com.fasterxml.jackson.annotation.JsonCreator
    public KnowledgeToolResult(
            @com.fasterxml.jackson.annotation.JsonProperty("keyword") String keyword,
            @com.fasterxml.jackson.annotation.JsonProperty("hits") List<KnowledgeHit> hits
    ) {
        this.keyword = keyword;
        this.hits = hits;
    }

    public String keyword() {
        return keyword;
    }

    public String getKeyword() {
        return keyword;
    }

    public List<KnowledgeHit> hits() {
        return hits;
    }

    public List<KnowledgeHit> getHits() {
        return hits;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof KnowledgeToolResult)) {
            return false;
        }
        KnowledgeToolResult that = (KnowledgeToolResult) other;
        return java.util.Objects.equals(keyword, that.keyword) && java.util.Objects.equals(hits, that.hits);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(keyword, hits);
    }

    @Override
    public String toString() {
        return "KnowledgeToolResult[" + "keyword=" + keyword + ", " + "hits=" + hits + ']';
    }


    public static final class KnowledgeHit {
    private final Long chunkId;
    private final Long documentId;
    private final Long spaceId;
    private final String title;
    private final String content;
    private final double score;

    @com.fasterxml.jackson.annotation.JsonCreator
    public KnowledgeHit(
            @com.fasterxml.jackson.annotation.JsonProperty("chunkId") Long chunkId,
            @com.fasterxml.jackson.annotation.JsonProperty("documentId") Long documentId,
            @com.fasterxml.jackson.annotation.JsonProperty("spaceId") Long spaceId,
            @com.fasterxml.jackson.annotation.JsonProperty("title") String title,
            @com.fasterxml.jackson.annotation.JsonProperty("content") String content,
            @com.fasterxml.jackson.annotation.JsonProperty("score") double score
    ) {
        this.chunkId = chunkId;
        this.documentId = documentId;
        this.spaceId = spaceId;
        this.title = title;
        this.content = content;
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
        if (!(other instanceof KnowledgeHit)) {
            return false;
        }
        KnowledgeHit that = (KnowledgeHit) other;
        return java.util.Objects.equals(chunkId, that.chunkId) && java.util.Objects.equals(documentId, that.documentId) && java.util.Objects.equals(spaceId, that.spaceId) && java.util.Objects.equals(title, that.title) && java.util.Objects.equals(content, that.content) && Double.compare(score, that.score) == 0;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(chunkId, documentId, spaceId, title, content, score);
    }

    @Override
    public String toString() {
        return "KnowledgeHit[" + "chunkId=" + chunkId + ", " + "documentId=" + documentId + ", " + "spaceId=" + spaceId + ", " + "title=" + title + ", " + "content=" + content + ", " + "score=" + score + ']';
    }


}

}
