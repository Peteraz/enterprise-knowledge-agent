package com.payment.agent.knowledge.domain.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 知识空间成员关系，用于判断用户是否可以访问某个知识空间。
 */
@Data
public class KbSpaceMember {

    /**
     * 成员关系主键。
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

    private Long spaceId;

    private Long userId;

    private String role;

    private Integer status;

}
