package com.payment.agent.user.domain.entity;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 系统角色数据模型。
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
