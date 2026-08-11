package com.payment.agent.user.service;

import com.payment.agent.user.api.request.LoginRequest;
import com.payment.agent.user.api.request.RegisterRequest;
import com.payment.agent.user.api.response.TokenResponse;
import com.payment.agent.user.api.response.UserProfileResponse;
import com.payment.agent.user.domain.model.AuthenticatedUser;

/**
 * 认证服务接口。
 */
public interface AuthService {

    UserProfileResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    void logout(String token);

    AuthenticatedUser loadAuthenticatedUser(Long userId);
}
