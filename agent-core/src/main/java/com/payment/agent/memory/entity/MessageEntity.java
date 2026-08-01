package com.payment.agent.memory.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * @author Payment Agent Team
 * @description Long-term Agent message entity.
 * @since 0.0.1
 */
@Data
public class MessageEntity {

    /**
     * 消息主键，由应用侧生成。
     */
    private Long id;

    /**
     * 所属会话主键。
     */
    private Long conversationId;

    /**
     * 消息角色，例如 USER、ASSISTANT。
     */
    private String role;

    /**
     * 消息正文。
     */
    private String content;

    /**
     * 本条消息消耗的 Token 数量。
     */
    private Integer tokenCount;

    /**
     * 消息创建时间。
     */
    private LocalDateTime createdTime;

}
