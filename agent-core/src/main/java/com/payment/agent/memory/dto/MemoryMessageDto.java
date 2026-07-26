package com.payment.agent.memory.dto;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Short-term memory message DTO.
 */
public record MemoryMessageDto(
        String role,
        String content,
        String createdTime
) {
}
