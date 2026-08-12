package com.payment.agent.common.observability;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestCorrelationFilterTest {

    @Test
    void shouldPropagateValidRequestIdAndClearMdcAfterRequest() throws Exception {
        ObservabilityProperties properties = new ObservabilityProperties();
        properties.setSlowRequestThreshold(Duration.ofHours(1));
        RequestCorrelationFilter filter = new RequestCorrelationFilter(properties);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/health");
        request.addHeader(RequestCorrelation.REQUEST_ID_HEADER, "request-123");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                assertEquals("request-123", MDC.get(RequestCorrelation.MDC_REQUEST_ID)));

        assertEquals("request-123", response.getHeader(RequestCorrelation.REQUEST_ID_HEADER));
        assertNull(MDC.get(RequestCorrelation.MDC_REQUEST_ID));
    }

    @Test
    void shouldReplaceInvalidExternalRequestId() throws Exception {
        ObservabilityProperties properties = new ObservabilityProperties();
        properties.setSlowRequestThreshold(Duration.ofHours(1));
        RequestCorrelationFilter filter = new RequestCorrelationFilter(properties);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/health");
        request.addHeader(RequestCorrelation.REQUEST_ID_HEADER, "invalid request id");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
        });

        String responseRequestId = response.getHeader(RequestCorrelation.REQUEST_ID_HEADER);
        assertTrue(responseRequestId.matches("[A-Za-z0-9-]{36}"));
        assertNull(MDC.get(RequestCorrelation.MDC_REQUEST_ID));
    }
}