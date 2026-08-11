package com.payment.agent.user.security;

import com.payment.agent.user.api.response.TokenResponse;

/**
 * JWT令牌服务接口。
 */
public interface JwtTokenService {

    TokenResponse issueToken(Long userId, String username);

    JwtClaims parse(String token);

    boolean isActive(JwtClaims claims, String token);

    void revoke(String token);
}
