package com.payment.agent.user.api.response;

import java.util.List;

/**
 * 用户资料响应参数。
 */
public final class UserProfileResponse {
    private final Long userId;
    private final String username;
    private final String displayName;
    private final List<String> roles;
    private final List<String> permissions;

    @com.fasterxml.jackson.annotation.JsonCreator
    public UserProfileResponse(
            @com.fasterxml.jackson.annotation.JsonProperty("userId") Long userId,
            @com.fasterxml.jackson.annotation.JsonProperty("username") String username,
            @com.fasterxml.jackson.annotation.JsonProperty("displayName") String displayName,
            @com.fasterxml.jackson.annotation.JsonProperty("roles") List<String> roles,
            @com.fasterxml.jackson.annotation.JsonProperty("permissions") List<String> permissions
    ) {
        this.userId = userId;
        this.username = username;
        this.displayName = displayName;
        this.roles = roles;
        this.permissions = permissions;
    }

    public Long userId() {
        return userId;
    }

    public Long getUserId() {
        return userId;
    }

    public String username() {
        return username;
    }

    public String getUsername() {
        return username;
    }

    public String displayName() {
        return displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> roles() {
        return roles;
    }

    public List<String> getRoles() {
        return roles;
    }

    public List<String> permissions() {
        return permissions;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof UserProfileResponse)) {
            return false;
        }
        UserProfileResponse that = (UserProfileResponse) other;
        return java.util.Objects.equals(userId, that.userId) && java.util.Objects.equals(username, that.username) && java.util.Objects.equals(displayName, that.displayName) && java.util.Objects.equals(roles, that.roles) && java.util.Objects.equals(permissions, that.permissions);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(userId, username, displayName, roles, permissions);
    }

    @Override
    public String toString() {
        return "UserProfileResponse[" + "userId=" + userId + ", " + "username=" + username + ", " + "displayName=" + displayName + ", " + "roles=" + roles + ", " + "permissions=" + permissions + ']';
    }


}
