package com.payment.agent.mcp.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

class McpApiKeyAuthenticationFilterTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAuthenticateMcpRequestWithConfiguredApiKey() throws Exception {
        McpApiKeyAuthenticationFilter filter = new McpApiKeyAuthenticationFilter(properties());
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/mcp/sse");
        request.addHeader(McpApiKeyAuthenticationFilter.API_KEY_HEADER, "test-api-key");
        AtomicReference<Authentication> authentication = new AtomicReference<>();

        filter.doFilter(request, new MockHttpServletResponse(), (servletRequest, servletResponse) ->
                authentication.set(SecurityContextHolder.getContext().getAuthentication()));

        assertTrue(authentication.get().isAuthenticated());
        assertTrue(authentication.get().getAuthorities().stream()
                .anyMatch(authority -> McpApiKeyAuthenticationFilter.ORDER_READ_SCOPE.equals(authority.getAuthority())));
    }

    @Test
    void shouldRejectMcpRequestWithoutApiKey() throws Exception {
        McpApiKeyAuthenticationFilter filter = new McpApiKeyAuthenticationFilter(properties());
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/mcp/messages");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean chainInvoked = new AtomicBoolean(false);

        filter.doFilter(request, response, (servletRequest, servletResponse) -> chainInvoked.set(true));

        assertEquals(401, response.getStatus());
        assertFalse(chainInvoked.get());
    }

    private McpSecurityProperties properties() {
        McpSecurityProperties properties = new McpSecurityProperties();
        properties.setApiKey("test-api-key");
        properties.setScopes(new LinkedHashSet<>(List.of(
                McpApiKeyAuthenticationFilter.TOOL_EXECUTE_SCOPE,
                McpApiKeyAuthenticationFilter.ORDER_READ_SCOPE,
                McpApiKeyAuthenticationFilter.KNOWLEDGE_READ_SCOPE
        )));
        return properties;
    }
}
