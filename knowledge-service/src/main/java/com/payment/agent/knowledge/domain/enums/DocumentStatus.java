package com.payment.agent.knowledge.domain.enums;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document processing status.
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
