package com.payment.agent.memory.service;

import com.payment.agent.memory.dto.MemoryMessageDto;
import com.payment.agent.memory.entity.RedisConversationMemory;
import java.util.List;
import java.util.Optional;

/**
 * 记忆服务接口。
 */
public interface MemoryService {

    void saveUserMessage(Long userId, Long spaceId, String conversationId, String content);

    void saveAssistantMessage(Long userId, Long spaceId, String conversationId, String content);

    List<MemoryMessageDto> getRecentContext(String conversationId, int rounds);

    Optional<RedisConversationMemory> getConversationMemory(String conversationId);

    Optional<String> getActiveConversationId(Long userId);
}
