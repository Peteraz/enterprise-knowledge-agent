package com.payment.agent.memory.api.request;

/**
 * 创建会话请求参数。
 */
public class CreateConversationRequest {

    private String title;

    public CreateConversationRequest() {
    }

    public CreateConversationRequest(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
