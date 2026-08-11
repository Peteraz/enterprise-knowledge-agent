package com.payment.agent.user.domain.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 系统角色权限数据模型。
 */
@Data
public class SysRolePermission {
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
     * 角色主键。
     */
    private Long roleId;

    /**
     * 权限主键。
     */
    private Long permissionId;

}
