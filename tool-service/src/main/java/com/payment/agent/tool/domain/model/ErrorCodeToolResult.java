package com.payment.agent.tool.domain.model;

/**
 * 错误错误码工具结果数据模型。
 */
public final class ErrorCodeToolResult {
    private final String errorCode;
    private final String description;
    private final String reason;
    private final String suggestion;
    private final String escalationPolicy;

    @com.fasterxml.jackson.annotation.JsonCreator
    public ErrorCodeToolResult(
            @com.fasterxml.jackson.annotation.JsonProperty("errorCode") String errorCode,
            @com.fasterxml.jackson.annotation.JsonProperty("description") String description,
            @com.fasterxml.jackson.annotation.JsonProperty("reason") String reason,
            @com.fasterxml.jackson.annotation.JsonProperty("suggestion") String suggestion,
            @com.fasterxml.jackson.annotation.JsonProperty("escalationPolicy") String escalationPolicy
    ) {
        this.errorCode = errorCode;
        this.description = description;
        this.reason = reason;
        this.suggestion = suggestion;
        this.escalationPolicy = escalationPolicy;
    }

    public String errorCode() {
        return errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String description() {
        return description;
    }

    public String getDescription() {
        return description;
    }

    public String reason() {
        return reason;
    }

    public String getReason() {
        return reason;
    }

    public String suggestion() {
        return suggestion;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public String escalationPolicy() {
        return escalationPolicy;
    }

    public String getEscalationPolicy() {
        return escalationPolicy;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ErrorCodeToolResult)) {
            return false;
        }
        ErrorCodeToolResult that = (ErrorCodeToolResult) other;
        return java.util.Objects.equals(errorCode, that.errorCode) && java.util.Objects.equals(description, that.description) && java.util.Objects.equals(reason, that.reason) && java.util.Objects.equals(suggestion, that.suggestion) && java.util.Objects.equals(escalationPolicy, that.escalationPolicy);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(errorCode, description, reason, suggestion, escalationPolicy);
    }

    @Override
    public String toString() {
        return "ErrorCodeToolResult[" + "errorCode=" + errorCode + ", " + "description=" + description + ", " + "reason=" + reason + ", " + "suggestion=" + suggestion + ", " + "escalationPolicy=" + escalationPolicy + ']';
    }


}
