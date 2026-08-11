package com.payment.agent.rag.api.response;

import java.util.List;

/**
 * 聊天响应参数。
 */
public final class ChatResponse {
    private final String answer;
    private final List<KnowledgeSearchResponse.SearchHit> references;

    @com.fasterxml.jackson.annotation.JsonCreator
    public ChatResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("answer") String answer,
            @com.fasterxml.jackson.annotation.JsonProperty("references") List<KnowledgeSearchResponse.SearchHit> references
    ) {
        this.answer = answer;
        this.references = references;
    }

    public String answer() {
        return answer;
    }

    public String getAnswer() {
        return answer;
    }

    public List<KnowledgeSearchResponse.SearchHit> references() {
        return references;
    }

    public List<KnowledgeSearchResponse.SearchHit> getReferences() {
        return references;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ChatResponse)) {
            return false;
        }
        ChatResponse that = (ChatResponse) other;
        return java.util.Objects.equals(answer, that.answer) && java.util.Objects.equals(references, that.references);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(answer, references);
    }

    @Override
    public String toString() {
        return "ChatResponse[" + "answer=" + answer + ", " + "references=" + references + ']';
    }


}
