package com.payment.agent.knowledge.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 知识空间成员关系，用于判断用户是否可以访问某个知识空间。
 */
@TableName("kb_space_member")
public class KbSpaceMember extends BaseEntity {

    private Long spaceId;

    private Long userId;

    private String role;

    private Integer status;

    public Long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Long spaceId) {
        this.spaceId = spaceId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
