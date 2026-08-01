package com.payment.agent.user.domain.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RBAC permission entity.
 */
@Data
public class SysPermission {
    /** 权限主键。 */ private Long id;
    /** 创建时间。 */ private LocalDateTime createdTime;
    /** 更新时间。 */ private LocalDateTime updatedTime;
    /** 创建人主键。 */ private Long createdBy;
    /** 更新人主键。 */ private Long updatedBy;
    /** 逻辑删除标记。 */ private Integer deleted;

    /** 权限编码。 */
    private String permissionCode;

    /** 权限名称。 */
    private String permissionName;

    /** 资源类型。 */
    private String resourceType;

    /** 资源路径。 */
    private String resourcePath;

    /** 权限状态。 */
    private Integer status;

}
