package com.payment.agent.knowledge.domain.model;

/**
 * 文本分块数据模型。
 */
public class TextChunk {

    private final Integer index;
    private final String content;
    private final Integer tokenEstimate;

    public TextChunk(Integer index, String content, Integer tokenEstimate) {
        this.index = index;
        this.content = content;
        this.tokenEstimate = tokenEstimate;
    }

    public Integer getIndex() {
        return index;
    }

    public String getContent() {
        return content;
    }

    public Integer getTokenEstimate() {
        return tokenEstimate;
    }
}
