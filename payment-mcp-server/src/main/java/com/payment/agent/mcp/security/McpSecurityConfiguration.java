package com.payment.agent.mcp.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(McpSecurityProperties.class)
public class McpSecurityConfiguration {

    @Bean
    public SecurityFilterChain mcpSecurityFilterChain(HttpSecurity http, McpApiKeyAuthenticationFilter apiKeyAuthenticationFilter)
            throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/mcp/sse", "/mcp/messages")
                        .hasAuthority(McpApiKeyAuthenticationFilter.TOOL_EXECUTE_SCOPE)
                        .anyRequest().denyAll())
                .addFilterBefore(apiKeyAuthenticationFilter, AnonymousAuthenticationFilter.class);
        return http.build();
    }
}
