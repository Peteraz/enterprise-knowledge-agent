package com.payment.agent.common.exception;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.common.observability.RequestCorrelation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @AfterEach
    void clearRequestId() {
        MDC.remove(RequestCorrelation.MDC_REQUEST_ID);
    }

    @Test
    void shouldMapNotFoundBusinessExceptionToHttp404AndKeepRequestId() {
        MDC.put(RequestCorrelation.MDC_REQUEST_ID, "request-123");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/knowledge/documents/1");

        ResponseEntity<ApiResult<Void>> response = handler.handleBusinessException(
                new BusinessException(ErrorCode.NOT_FOUND, "知识文档不存在"), request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(ErrorCode.NOT_FOUND, response.getBody().getCode());
        assertEquals("request-123", response.getBody().getRequestId());
    }

    @Test
    void shouldHideUnexpectedExceptionDetails() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/knowledge/documents");

        ResponseEntity<ApiResult<Void>> response = handler.handleUnexpectedException(
                new IllegalStateException("database password leaked"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(ErrorCode.INTERNAL_ERROR, response.getBody().getCode());
        assertEquals("系统繁忙，请稍后重试", response.getBody().getMessage());
    }
}