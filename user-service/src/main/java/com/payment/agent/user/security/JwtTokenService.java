package com.payment.agent.user.security;

import com.payment.agent.user.api.response.TokenResponse;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description JWT lifecycle service.
 */
public interface JwtTokenService {

    TokenResponse issueToken(Long userId, String username);

    JwtClaims parse(String token);

    boolean isActive(JwtClaims claims, String token);

    void revoke(String token);
}
