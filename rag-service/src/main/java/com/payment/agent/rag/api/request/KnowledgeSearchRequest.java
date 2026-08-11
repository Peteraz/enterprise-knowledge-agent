package com.payment.agent.rag.api.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * 知识检索请求参数。
 */
public class KnowledgeSearchRequest {

    @NotBlank
    private String query;

    private Long spaceId;

    @Min(1)
    @Max(20)
    private Integer topK;

    public KnowledgeSearchRequest() {
    }

    public KnowledgeSearchRequest(String query, Long spaceId, Integer topK) {
        this.query = query;
        this.spaceId = spaceId;
        this.topK = topK;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Long spaceId) {
        this.spaceId = spaceId;
    }

    public Integer getTopK() {
        return topK;
    }

    public void setTopK(Integer topK) {
        this.topK = topK;
    }
}
