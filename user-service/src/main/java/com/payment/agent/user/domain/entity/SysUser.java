package com.payment.agent.user.domain.entity;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.ToString;

/**
 * @author Payment Agent Team
 * @description System user entity.
 * @since 0.0.1
 */
@Data
@ToString(exclude = "passwordHash")
public class SysUser {
    /**
     * 用户主键。
     */
    private Long id;
    /**
     * 创建时间。
     */
    private LocalDateTime createdTime;
    /**
     * 更新时间。
     */
    private LocalDateTime updatedTime;
    /**
     * 创建人主键。
     */
    private Long createdBy;
    /**
     * 更新人主键。
     */
    private Long updatedBy;
    /**
     * 逻辑删除标记。
     */
    private Integer deleted;

    /**
     * 登录用户名。
     */
    private String username;

    /**
     * 加密后的密码摘要。
     */
    private String passwordHash;

    /**
     * 用户展示名称。
     */
    private String displayName;

    /**
     * 用户邮箱。
     */
    private String email;

    /**
     * 账号状态。
     */
    private Integer status;

}
