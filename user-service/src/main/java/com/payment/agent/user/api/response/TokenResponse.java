package com.payment.agent.user.api.response;

import java.time.Instant;

/**
 * 令牌响应参数。
 */
public final class TokenResponse {
    private final String tokenType;
    private final String accessToken;
    private final Instant expiresAt;

    @com.fasterxml.jackson.annotation.JsonCreator
    public TokenResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("tokenType") String tokenType,
            @com.fasterxml.jackson.annotation.JsonProperty("accessToken") String accessToken,
            @com.fasterxml.jackson.annotation.JsonProperty("expiresAt") Instant expiresAt
    ) {
        this.tokenType = tokenType;
        this.accessToken = accessToken;
        this.expiresAt = expiresAt;
    }

    public String tokenType() {
        return tokenType;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String accessToken() {
        return accessToken;
    }

    public String getAccessToken() {
        return accessToken;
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
        if (!(other instanceof TokenResponse)) {
            return false;
        }
        TokenResponse that = (TokenResponse) other;
        return java.util.Objects.equals(tokenType, that.tokenType) && java.util.Objects.equals(accessToken, that.accessToken) && java.util.Objects.equals(expiresAt, that.expiresAt);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(tokenType, accessToken, expiresAt);
    }

    @Override
    public String toString() {
        return "TokenResponse[" + "tokenType=" + tokenType + ", " + "accessToken=" + accessToken + ", " + "expiresAt=" + expiresAt + ']';
    }


}
