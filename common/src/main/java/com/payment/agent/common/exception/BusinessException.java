package com.payment.agent.common.exception;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Base business exception.
 */
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
