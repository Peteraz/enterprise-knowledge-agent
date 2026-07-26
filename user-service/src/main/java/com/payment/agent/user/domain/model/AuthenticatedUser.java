package com.payment.agent.user.domain.model;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Authenticated user snapshot used by security context and APIs.
 */
public record AuthenticatedUser(
        Long userId,
        String username,
        String displayName,
        List<String> roleCodes,
        List<String> permissionCodes
) {
}
