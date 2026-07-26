package com.payment.agent.user.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description User registration request.
 */
public record RegisterRequest(
        @NotBlank
        @Size(min = 4, max = 32)
        @Pattern(regexp = "^[a-zA-Z0-9_]+$")
        String username,

        @NotBlank
        @Size(min = 8, max = 64)
        String password,

        @NotBlank
        @Size(max = 64)
        String displayName,

        @Email
        @Size(max = 128)
        String email,

        @Pattern(regexp = "ADMIN|OPERATOR|DEVELOPER", flags = Pattern.Flag.CASE_INSENSITIVE)
        String roleCode
) {
}
