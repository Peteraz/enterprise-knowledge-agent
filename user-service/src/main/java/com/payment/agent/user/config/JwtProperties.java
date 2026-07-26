package com.payment.agent.user.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description JWT configuration properties.
 */
@ConfigurationProperties(prefix = "payment-agent.security.jwt")
public class JwtProperties {

    private String issuer;

    private String secret;

    private Duration accessTokenTtl = Duration.ofHours(2);

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public Duration getAccessTokenTtl() {
        return accessTokenTtl;
    }

    public void setAccessTokenTtl(Duration accessTokenTtl) {
        this.accessTokenTtl = accessTokenTtl;
    }
}
