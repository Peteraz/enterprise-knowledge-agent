package com.payment.agent.user.domain.enums;

import java.util.Arrays;

/**
 * 角色编码枚举。
 */
public enum RoleCode {

    ADMIN,
    OPERATOR,
    DEVELOPER;

    public static RoleCode from(String value) {
        return Arrays.stream(values())
                .filter(roleCode -> roleCode.name().equalsIgnoreCase(value))
                .findFirst()
                .orElse(OPERATOR);
    }
}
