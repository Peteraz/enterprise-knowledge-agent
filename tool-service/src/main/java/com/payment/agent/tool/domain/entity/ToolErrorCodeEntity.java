package com.payment.agent.tool.domain.entity;

import lombok.Data;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @description 工具调用使用的错误码知识字典。
 * @since 0.0.1
 */
@Data
public class ToolErrorCodeEntity {

    /**
     * 错误码工具数据主键。
     */
    private Long id;

    /**
     * 支付渠道错误码。
     */
    private String errorCode;

    /**
     * 错误现象描述。
     */
    private String description;

    /**
     * 错误原因。
     */
    private String reason;

    /**
     * 处理建议。
     */
    private String suggestion;

    /**
     * 升级处理策略。
     */
    private String escalationPolicy;

    /**
     * 数据状态：1 启用，0 停用。
     */
    private Integer status;

}
