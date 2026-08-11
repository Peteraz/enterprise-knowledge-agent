package com.payment.agent.mcp.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "payment-agent.mcp.security")
public class McpSecurityProperties {

    @NotBlank
    private String apiKey;

    @NotEmpty
    private Set<@NotBlank String> scopes = new LinkedHashSet<>();

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public Set<String> getScopes() {
        return Set.copyOf(scopes);
    }

    public void setScopes(Set<String> scopes) {
        this.scopes = scopes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(scopes);
    }
}
