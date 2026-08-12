package com.payment.agent.common.exception;

/**
 * 业务异常类型。
 */
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 在适配外部依赖异常时保留根因，供统一异常边界记录诊断日志。
     */
    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}