package com.payment.agent.user.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RBAC permission entity.
 */
@TableName("sys_permission")
public class SysPermission extends BaseEntity {

    private String permissionCode;

    private String permissionName;

    private String resourceType;

    private String resourcePath;

    private Integer status;

    public String getPermissionCode() {
        return permissionCode;
    }

    public void setPermissionCode(String permissionCode) {
        this.permissionCode = permissionCode;
    }

    public String getPermissionName() {
        return permissionName;
    }

    public void setPermissionName(String permissionName) {
        this.permissionName = permissionName;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public void setResourcePath(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
