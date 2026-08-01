package com.payment.agent.memory.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * @author Payment Agent Team
 * @description Long-term Agent conversation entity.
 * @since 0.0.1
 */
@Data
public class ConversationEntity {

    /**
     * 会话主键。
     */
    private Long id;

    /**
     * 会话所属用户主键。
     */
    private Long userId;

    /**
     * 会话标题。
     */
    private String title;

    /**
     * 会话状态：1 活跃，2 已归档。
     */
    private Integer status;

    /**
     * 会话创建时间。
     */
    private LocalDateTime createdTime;

    /**
     * 会话最后更新时间。
     */
    private LocalDateTime updatedTime;

}
