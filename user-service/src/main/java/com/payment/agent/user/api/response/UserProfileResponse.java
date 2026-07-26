package com.payment.agent.user.api.response;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Current user profile response.
 */
public record UserProfileResponse(
        Long userId,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions
) {
}
