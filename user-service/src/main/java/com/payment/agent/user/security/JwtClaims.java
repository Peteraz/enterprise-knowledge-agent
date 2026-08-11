package com.payment.agent.user.security;

import java.time.Instant;

/**
 * JWT声明数据模型。
 */
public final class JwtClaims {
    private final Long userId;
    private final String username;
    private final String tokenId;
    private final Instant expiresAt;

    @com.fasterxml.jackson.annotation.JsonCreator
    public JwtClaims(
            @com.fasterxml.jackson.annotation.JsonProperty("userId") Long userId,
            @com.fasterxml.jackson.annotation.JsonProperty("username") String username,
            @com.fasterxml.jackson.annotation.JsonProperty("tokenId") String tokenId,
            @com.fasterxml.jackson.annotation.JsonProperty("expiresAt") Instant expiresAt
    ) {
        this.userId = userId;
        this.username = username;
        this.tokenId = tokenId;
        this.expiresAt = expiresAt;
    }

    public Long userId() {
        return userId;
    }

    public Long getUserId() {
        return userId;
    }

    public String username() {
        return username;
    }

    public String getUsername() {
        return username;
    }

    public String tokenId() {
        return tokenId;
    }

    public String getTokenId() {
        return tokenId;
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof JwtClaims)) {
            return false;
        }
        JwtClaims that = (JwtClaims) other;
        return java.util.Objects.equals(userId, that.userId) && java.util.Objects.equals(username, that.username) && java.util.Objects.equals(tokenId, that.tokenId) && java.util.Objects.equals(expiresAt, that.expiresAt);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(userId, username, tokenId, expiresAt);
    }

    @Override
    public String toString() {
        return "JwtClaims[" + "userId=" + userId + ", " + "username=" + username + ", " + "tokenId=" + tokenId + ", " + "expiresAt=" + expiresAt + ']';
    }


}
