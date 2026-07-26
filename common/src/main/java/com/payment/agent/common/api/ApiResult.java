package com.payment.agent.common.api;

import java.time.Instant;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Standard API response wrapper.
 */
public record ApiResult<T>(Integer code, String message, T data, Long timestamp) {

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
