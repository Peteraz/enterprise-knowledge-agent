package com.payment.agent.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RAG runtime configuration.
 */
@ConfigurationProperties(prefix = "payment-agent.rag")
public class RagProperties {

    private String indexName = "kb_document_chunk_index";

    private int embeddingDimensions = 1536;

    private int topK = 5;

    private int candidateMultiplier = 3;

    private double minScore = 1.5D;

    private double highConfidenceScore = 1.75D;

    private int minKeywordMatches = 1;

    private Chunk chunk = new Chunk();

    public String getIndexName() {
        return indexName;
    }

    public void setIndexName(String indexName) {
        this.indexName = indexName;
    }

    public int getEmbeddingDimensions() {
        return embeddingDimensions;
    }

    public void setEmbeddingDimensions(int embeddingDimensions) {
        this.embeddingDimensions = embeddingDimensions;
    }

    public int getTopK() {
        return topK;
    }

    public void setTopK(int topK) {
        this.topK = topK;
    }

    public int getCandidateMultiplier() {
        return candidateMultiplier;
    }

    public void setCandidateMultiplier(int candidateMultiplier) {
        this.candidateMultiplier = candidateMultiplier;
    }

    public double getMinScore() {
        return minScore;
    }

    public void setMinScore(double minScore) {
        this.minScore = minScore;
    }

    public double getHighConfidenceScore() {
        return highConfidenceScore;
    }

    public void setHighConfidenceScore(double highConfidenceScore) {
        this.highConfidenceScore = highConfidenceScore;
    }

    public int getMinKeywordMatches() {
        return minKeywordMatches;
    }

    public void setMinKeywordMatches(int minKeywordMatches) {
        this.minKeywordMatches = minKeywordMatches;
    }

    public Chunk getChunk() {
        return chunk;
    }

    public void setChunk(Chunk chunk) {
        this.chunk = chunk;
    }

    public static class Chunk {

        private int targetSize = 800;

        private int overlapSize = 120;

        public int getTargetSize() {
            return targetSize;
        }

        public void setTargetSize(int targetSize) {
            this.targetSize = targetSize;
        }

        public int getOverlapSize() {
            return overlapSize;
        }

        public void setOverlapSize(int overlapSize) {
            this.overlapSize = overlapSize;
        }
    }
}
