package com.payment.agent.user.api.response;

import java.time.Instant;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description JWT token response.
 */
public record TokenResponse(
        String tokenType,
        String accessToken,
        Instant expiresAt
) {
}
