package com.payment.agent.common.api;

import com.payment.agent.common.observability.RequestCorrelation;
import java.time.Instant;

/**
 * 统一接口响应，错误场景会携带请求关联标识，便于用户与运维定位同一次调用。
 */
public final class ApiResult<T> {

    private final Integer code;
    private final String message;
    private final T data;
    private final Long timestamp;
    private final String requestId;

    @com.fasterxml.jackson.annotation.JsonCreator
    public ApiResult(
            @com.fasterxml.jackson.annotation.JsonProperty("code") Integer code,
            @com.fasterxml.jackson.annotation.JsonProperty("message") String message,
            @com.fasterxml.jackson.annotation.JsonProperty("data") T data,
            @com.fasterxml.jackson.annotation.JsonProperty("timestamp") Long timestamp,
            @com.fasterxml.jackson.annotation.JsonProperty("requestId") String requestId
    ) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp;
        this.requestId = requestId;
    }

    /**
     * 保留旧构造器，避免内部调用方因异常契约扩展而中断。
     */
    public ApiResult(Integer code, String message, T data, Long timestamp) {
        this(code, message, data, timestamp, RequestCorrelation.currentRequestId());
    }

    public Integer code() {
        return code;
    }

    public Integer getCode() {
        return code;
    }

    public String message() {
        return message;
    }

    public String getMessage() {
        return message;
    }

    public T data() {
        return data;
    }

    public T getData() {
        return data;
    }

    public Long timestamp() {
        return timestamp;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public String requestId() {
        return requestId;
    }

    public String getRequestId() {
        return requestId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ApiResult<?>)) {
            return false;
        }
        ApiResult<?> that = (ApiResult<?>) other;
        return java.util.Objects.equals(code, that.code)
                && java.util.Objects.equals(message, that.message)
                && java.util.Objects.equals(data, that.data)
                && java.util.Objects.equals(timestamp, that.timestamp)
                && java.util.Objects.equals(requestId, that.requestId);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(code, message, data, timestamp, requestId);
    }

    @Override
    public String toString() {
        return "ApiResult[" + "code=" + code + ", " + "message=" + message + ", " + "data=" + data
                + ", " + "timestamp=" + timestamp + ", " + "requestId=" + requestId + ']';
    }

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(0, "success", data, Instant.now().toEpochMilli(), RequestCorrelation.currentRequestId());
    }

    public static <T> ApiResult<T> success() {
        return success(null);
    }

    public static <T> ApiResult<T> failure(Integer code, String message) {
        return new ApiResult<>(code, message, null, Instant.now().toEpochMilli(), RequestCorrelation.currentRequestId());
    }
}