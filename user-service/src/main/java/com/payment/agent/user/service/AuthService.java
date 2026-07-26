package com.payment.agent.user.service;

import com.payment.agent.user.api.request.LoginRequest;
import com.payment.agent.user.api.request.RegisterRequest;
import com.payment.agent.user.api.response.TokenResponse;
import com.payment.agent.user.api.response.UserProfileResponse;
import com.payment.agent.user.domain.model.AuthenticatedUser;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Authentication application service contract.
 */
public interface AuthService {

    UserProfileResponse register(RegisterRequest request);

    TokenResponse login(LoginRequest request);

    void logout(String token);

    AuthenticatedUser loadAuthenticatedUser(Long userId);
}
