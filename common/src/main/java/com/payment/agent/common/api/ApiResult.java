package com.payment.agent.common.api;

import java.time.Instant;

/**
 * 接口结果数据模型。
 */
public final class ApiResult<T> {
    private final Integer code;
    private final String message;
    private final T data;
    private final Long timestamp;

    @com.fasterxml.jackson.annotation.JsonCreator
    public ApiResult(
            @com.fasterxml.jackson.annotation.JsonProperty("code") Integer code,
            @com.fasterxml.jackson.annotation.JsonProperty("message") String message,
            @com.fasterxml.jackson.annotation.JsonProperty("data") T data,
            @com.fasterxml.jackson.annotation.JsonProperty("timestamp") Long timestamp
    ) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = timestamp;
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

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ApiResult<?>)) {
            return false;
        }
        ApiResult<?> that = (ApiResult<?>) other;
        return java.util.Objects.equals(code, that.code) && java.util.Objects.equals(message, that.message) && java.util.Objects.equals(data, that.data) && java.util.Objects.equals(timestamp, that.timestamp);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(code, message, data, timestamp);
    }

    @Override
    public String toString() {
        return "ApiResult[" + "code=" + code + ", " + "message=" + message + ", " + "data=" + data + ", " + "timestamp=" + timestamp + ']';
    }


    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(0, "success", data, Instant.now().toEpochMilli());
    }

    public static <T> ApiResult<T> success() {
        return success(null);
    }

    public static <T> ApiResult<T> failure(Integer code, String message) {
        return new ApiResult<>(code, message, null, Instant.now().toEpochMilli());
    }

}
