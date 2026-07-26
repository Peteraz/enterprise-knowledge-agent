package com.payment.agent.user.domain.enums;

import java.util.Arrays;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Built-in business roles.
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
