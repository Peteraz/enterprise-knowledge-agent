package com.payment.agent.user.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登录请求参数。
 */
public final class LoginRequest {
    private final String username;
    private final String password;

    @com.fasterxml.jackson.annotation.JsonCreator
    public LoginRequest(
            @com.fasterxml.jackson.annotation.JsonProperty("username") @NotBlank
        @Size(max = 32)
        String username,
            @com.fasterxml.jackson.annotation.JsonProperty("password") @NotBlank
        @Size(max = 64)
        String password
    ) {
        this.username = username;
        this.password = password;
    }

    public String username() {
        return username;
    }

    public String getUsername() {
        return username;
    }

    public String password() {
        return password;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof LoginRequest)) {
            return false;
        }
        LoginRequest that = (LoginRequest) other;
        return java.util.Objects.equals(username, that.username) && java.util.Objects.equals(password, that.password);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(username, password);
    }

    @Override
    public String toString() {
        return "LoginRequest[" + "username=" + username + ", " + "password=" + password + ']';
    }


}
