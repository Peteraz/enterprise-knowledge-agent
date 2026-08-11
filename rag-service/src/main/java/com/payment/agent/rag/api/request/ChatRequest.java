package com.payment.agent.rag.api.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 聊天请求参数。
 */
@Data
public class ChatRequest {

    @NotBlank
    private String question;

    private Long spaceId;

    @Min(1)
    @Max(20)
    private Integer topK;

    public ChatRequest() {
    }

    public ChatRequest(String question, Long spaceId, Integer topK) {
        this.question = question;
        this.spaceId = spaceId;
        this.topK = topK;
    }
}
