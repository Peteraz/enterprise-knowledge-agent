package com.payment.agent.tool.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 工具调用使用的错误码知识字典。
 */
@TableName("tool_error_code")
public class ToolErrorCodeEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String errorCode;

    private String description;

    private String reason;

    private String suggestion;

    private String escalationPolicy;

    private Integer status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public String getEscalationPolicy() {
        return escalationPolicy;
    }

    public void setEscalationPolicy(String escalationPolicy) {
        this.escalationPolicy = escalationPolicy;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
