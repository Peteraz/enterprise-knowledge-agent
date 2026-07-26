package com.payment.agent.user.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description User login request.
 */
public record LoginRequest(
        @NotBlank
        @Size(max = 32)
        String username,

        @NotBlank
        @Size(max = 64)
        String password
) {
}
