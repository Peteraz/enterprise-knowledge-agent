package com.payment.agent.memory.service;

import com.payment.agent.memory.dto.MemoryMessageDto;
import com.payment.agent.memory.entity.RedisConversationMemory;
import java.util.List;
import java.util.Optional;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Agent short-term memory service contract.
 */
public interface MemoryService {

    void saveUserMessage(Long userId, Long spaceId, String conversationId, String content);

    void saveAssistantMessage(Long userId, Long spaceId, String conversationId, String content);

    List<MemoryMessageDto> getRecentContext(String conversationId, int rounds);

    Optional<RedisConversationMemory> getConversationMemory(String conversationId);

    Optional<String> getActiveConversationId(Long userId);
}
