package com.payment.agent.user.domain.enums;

/**
 * 用户枚举定义。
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
