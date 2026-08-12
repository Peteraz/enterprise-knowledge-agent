package com.payment.agent.common.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 为每个 HTTP 请求建立关联标识，并记录超时请求的基础诊断信息。
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestCorrelationFilter.class);
    private static final int MAX_REQUEST_ID_LENGTH = 64;

    private final ObservabilityProperties observabilityProperties;

    public RequestCorrelationFilter(ObservabilityProperties observabilityProperties) {
        this.observabilityProperties = observabilityProperties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestId = resolveRequestId(request.getHeader(RequestCorrelation.REQUEST_ID_HEADER));
        long startedAt = System.nanoTime();
        MDC.put(RequestCorrelation.MDC_REQUEST_ID, requestId);
        response.setHeader(RequestCorrelation.REQUEST_ID_HEADER, requestId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            long elapsedMillis = Duration.ofNanos(System.nanoTime() - startedAt).toMillis();
            if (elapsedMillis >= observabilityProperties.getSlowRequestThreshold().toMillis()) {
                log.warn("http_request_slow method={} path={} status={} durationMs={}", request.getMethod(),
                        request.getRequestURI(), response.getStatus(), elapsedMillis);
            }
            MDC.remove(RequestCorrelation.MDC_REQUEST_ID);
        }
    }

    private String resolveRequestId(String providedRequestId) {
        if (providedRequestId != null && providedRequestId.length() <= MAX_REQUEST_ID_LENGTH
                && providedRequestId.matches("[A-Za-z0-9_-]+")) {
            return providedRequestId;
        }
        return UUID.randomUUID().toString();
    }
}