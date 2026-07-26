package com.payment.agent.user.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.user.api.request.LoginRequest;
import com.payment.agent.user.api.request.RegisterRequest;
import com.payment.agent.user.api.response.TokenResponse;
import com.payment.agent.user.api.response.UserProfileResponse;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import com.payment.agent.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Authentication REST API.
 */
@Validated
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ApiResult<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResult.success(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResult<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResult.success(authService.login(request));
    }

    @PostMapping("/logout")
    public ApiResult<Void> logout(@RequestHeader("Authorization") String authorization) {
        authService.logout(authorization.substring(BEARER_PREFIX.length()));
        return ApiResult.success();
    }

    @GetMapping("/me")
    public ApiResult<UserProfileResponse> me(Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        return ApiResult.success(new UserProfileResponse(
                user.userId(),
                user.username(),
                user.displayName(),
                user.roleCodes(),
                user.permissionCodes()
        ));
    }
}
