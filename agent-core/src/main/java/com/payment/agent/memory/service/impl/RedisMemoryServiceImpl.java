package com.payment.agent.memory.service.impl;

import com.payment.agent.memory.dto.MemoryMessageDto;
import com.payment.agent.memory.entity.RedisConversationMemory;
import com.payment.agent.memory.repository.RedisConversationMemoryRepository;
import com.payment.agent.memory.service.MemoryService;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description 基于 Redis 的短期记忆服务，只保存最近上下文，用于 Agent 实时推理。
 */
@Service
public class RedisMemoryServiceImpl implements MemoryService {

    private static final String USER_ROLE = "USER";
    private static final String ASSISTANT_ROLE = "ASSISTANT";
    private static final int DEFAULT_MAX_MESSAGES = 20;

    private final RedisConversationMemoryRepository memoryRepository;
    private final Duration ttl;
    private final int maxMessages;

    public RedisMemoryServiceImpl(
            RedisConversationMemoryRepository memoryRepository,
            @Value("${payment-agent.memory.redis.ttl:PT24H}") Duration ttl,
            @Value("${payment-agent.memory.redis.max-messages:20}") int maxMessages
    ) {
        this.memoryRepository = memoryRepository;
        this.ttl = ttl;
        this.maxMessages = maxMessages > 0 ? maxMessages : DEFAULT_MAX_MESSAGES;
    }

    @Override
    public void saveUserMessage(Long userId, Long spaceId, String conversationId, String content) {
        saveMessage(userId, spaceId, conversationId, USER_ROLE, content);
    }

    @Override
    public void saveAssistantMessage(Long userId, Long spaceId, String conversationId, String content) {
        saveMessage(userId, spaceId, conversationId, ASSISTANT_ROLE, content);
    }

    private void saveMessage(Long userId, Long spaceId, String conversationId, String role, String content) {
        validateMessage(userId, conversationId, content);
        // Redis 只维护活跃会话的最近消息；完整历史由 MySQL 长期记忆负责保存。
        RedisConversationMemory memory = memoryRepository.findByConversationId(conversationId)
                .orElseGet(() -> new RedisConversationMemory(
                        conversationId,
                        userId,
                        spaceId,
                        null,
                        List.of(),
                        null
                ));

        List<MemoryMessageDto> messages = new ArrayList<>(memory.getRecentMessages());
        messages.add(new MemoryMessageDto(role, content, OffsetDateTime.now().toString()));
        memory.setUserId(userId);
        memory.setSpaceId(spaceId);
        memory.setRecentMessages(trimMessages(messages));
        memory.setUpdatedTime(OffsetDateTime.now().toString());

        // 每次写入都刷新 TTL，让持续对话保活，长期不活跃的上下文自动释放。
        memoryRepository.save(memory, ttl);
        memoryRepository.saveActiveConversationId(userId, conversationId, ttl);
    }

    @Override
    public List<MemoryMessageDto> getRecentContext(String conversationId, int rounds) {
        if (!StringUtils.hasText(conversationId) || rounds <= 0) {
            return List.of();
        }
        // 一轮对话通常包含用户消息和 AI 回复，因此按 rounds * 2 取最近消息。
        int messageLimit = Math.multiplyExact(rounds, 2);
        return memoryRepository.findByConversationId(conversationId)
                .map(RedisConversationMemory::getRecentMessages)
                .map(messages -> tail(messages, messageLimit))
                .orElseGet(List::of);
    }

    @Override
    public Optional<RedisConversationMemory> getConversationMemory(String conversationId) {
        if (!StringUtils.hasText(conversationId)) {
            return Optional.empty();
        }
        return memoryRepository.findByConversationId(conversationId);
    }

    @Override
    public Optional<String> getActiveConversationId(Long userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return memoryRepository.findActiveConversationId(userId);
    }

    private void validateMessage(Long userId, String conversationId, String content) {
        Objects.requireNonNull(userId, "userId is required");
        if (!StringUtils.hasText(conversationId)) {
            throw new IllegalArgumentException("conversationId is required");
        }
        if (!StringUtils.hasText(content)) {
            throw new IllegalArgumentException("content is required");
        }
    }

    private List<MemoryMessageDto> trimMessages(List<MemoryMessageDto> messages) {
        return tail(messages, maxMessages);
    }

    private List<MemoryMessageDto> tail(List<MemoryMessageDto> messages, int limit) {
        if (messages == null || messages.isEmpty()) {
            return List.of();
        }
        int fromIndex = Math.max(0, messages.size() - limit);
        return List.copyOf(messages.subList(fromIndex, messages.size()));
    }
}
