package com.payment.agent.knowledge.domain.enums;

/**
 * 文档枚举定义。
 */
public enum DocumentStatus {

    PROCESSING(0),
    INDEXED(1),
    FAILED(2);

    private final int code;

    DocumentStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
