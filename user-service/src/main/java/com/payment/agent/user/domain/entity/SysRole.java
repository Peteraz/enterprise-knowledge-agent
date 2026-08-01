package com.payment.agent.user.domain.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description RBAC role entity.
 */
@Data
public class SysRole {
    /** 角色主键。 */ private Long id;
    /** 创建时间。 */ private LocalDateTime createdTime;
    /** 更新时间。 */ private LocalDateTime updatedTime;
    /** 创建人主键。 */ private Long createdBy;
    /** 更新人主键。 */ private Long updatedBy;
    /** 逻辑删除标记。 */ private Integer deleted;

    /** 角色编码。 */
    private String roleCode;

    /** 角色名称。 */
    private String roleName;

    /** 角色说明。 */
    private String description;

    /** 角色状态。 */
    private Integer status;

}
