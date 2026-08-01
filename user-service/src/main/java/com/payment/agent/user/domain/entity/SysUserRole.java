package com.payment.agent.user.domain.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * @author Payment Agent Team
 * @description User-role relation entity.
 * @since 0.0.1
 */
@Data
public class SysUserRole {
    /**
     * 关联记录主键。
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
     * 用户主键。
     */
    private Long userId;

    /**
     * 角色主键。
     */
    private Long roleId;

}
