package com.payment.agent.user.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Role-permission relation entity.
 */
@TableName("sys_role_permission")
public class SysRolePermission extends BaseEntity {

    private Long roleId;

    private Long permissionId;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public Long getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(Long permissionId) {
        this.permissionId = permissionId;
    }
}
