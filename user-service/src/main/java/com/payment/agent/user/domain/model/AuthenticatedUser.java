package com.payment.agent.user.domain.model;

import lombok.Data;

import java.util.List;

/**
 * 已认证用户数据模型。
 */
@Data
public class AuthenticatedUser {

    private final Long userId;
    private final String username;
    private final String displayName;
    private final List<String> roleCodes;
    private final List<String> permissionCodes;

    public AuthenticatedUser(Long userId, String username, String displayName, List<String> roleCodes, List<String> permissionCodes) {
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
        this.roleCodes = roleCodes == null ? List.of() : List.copyOf(roleCodes);
        this.permissionCodes = permissionCodes == null ? List.of() : List.copyOf(permissionCodes);
    }
}
