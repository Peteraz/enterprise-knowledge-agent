package com.payment.agent.common.observability;

import org.slf4j.MDC;

/**
 * 维护请求关联标识，供日志和接口响应关联同一次调用。
 */
public final class RequestCorrelation {

    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String MDC_REQUEST_ID = "requestId";

    private RequestCorrelation() {
    }

    public static String currentRequestId() {
        return MDC.get(MDC_REQUEST_ID);
    }
}