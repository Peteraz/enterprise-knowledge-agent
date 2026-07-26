package com.payment.agent.user.security;

import java.time.Instant;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Parsed JWT claims required by server-side authentication.
 */
public record JwtClaims(Long userId, String username, String tokenId, Instant expiresAt) {
}
