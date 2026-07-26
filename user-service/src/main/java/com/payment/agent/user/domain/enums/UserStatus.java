package com.payment.agent.user.domain.enums;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description User account status.
 */
public enum UserStatus {

    ENABLED(1),
    DISABLED(0);

    private final int code;

    UserStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
