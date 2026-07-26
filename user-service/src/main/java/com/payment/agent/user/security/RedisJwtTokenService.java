package com.payment.agent.user.security;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.user.api.response.TokenResponse;
import com.payment.agent.user.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description JWT implementation backed by Redis token records.
 */
@Service
public class RedisJwtTokenService implements JwtTokenService {

    private static final String TOKEN_TYPE = "Bearer";
    private static final String TOKEN_KEY_PREFIX = "payment-agent:auth:token:";

    private final JwtProperties jwtProperties;
    private final StringRedisTemplate stringRedisTemplate;
    private final SecretKey secretKey;

    public RedisJwtTokenService(JwtProperties jwtProperties, StringRedisTemplate stringRedisTemplate) {
        this.jwtProperties = jwtProperties;
        this.stringRedisTemplate = stringRedisTemplate;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public TokenResponse issueToken(Long userId, String username) {
        String tokenId = UUID.randomUUID().toString();
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(jwtProperties.getAccessTokenTtl());
        String token = Jwts.builder()
                .issuer(jwtProperties.getIssuer())
                .subject(String.valueOf(userId))
                .id(tokenId)
                .claim("username", username)
                .issuedAt(Date.from(issuedAt))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey)
                .compact();

        stringRedisTemplate.opsForValue().set(tokenKey(userId, tokenId), token, jwtProperties.getAccessTokenTtl());
        return new TokenResponse(TOKEN_TYPE, token, expiresAt);
    }

    @Override
    public JwtClaims parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer(jwtProperties.getIssuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return new JwtClaims(
                    Long.valueOf(claims.getSubject()),
                    claims.get("username", String.class),
                    claims.getId(),
                    claims.getExpiration().toInstant()
            );
        } catch (JwtException | IllegalArgumentException exception) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid or expired token");
        }
    }

    @Override
    public boolean isActive(JwtClaims claims, String token) {
        String storedToken = stringRedisTemplate.opsForValue().get(tokenKey(claims.userId(), claims.tokenId()));
        return token.equals(storedToken);
    }

    @Override
    public void revoke(String token) {
        JwtClaims claims = parse(token);
        stringRedisTemplate.delete(tokenKey(claims.userId(), claims.tokenId()));
    }

    private String tokenKey(Long userId, String tokenId) {
        return TOKEN_KEY_PREFIX + userId + ":" + tokenId;
    }
}
