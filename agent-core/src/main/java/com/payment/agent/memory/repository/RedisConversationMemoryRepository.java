package com.payment.agent.memory.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.agent.memory.entity.RedisConversationMemory;
import java.time.Duration;
import java.util.Optional;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Redis operations for short-term Agent conversation memory.
 */
@Repository
public class RedisConversationMemoryRepository {

    private static final String ACTIVE_CONVERSATION_KEY_PREFIX = "agent:conversation:";
    private static final String CONVERSATION_MEMORY_KEY_PREFIX = "agent:memory:conversation:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public RedisConversationMemoryRepository(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void saveActiveConversationId(Long userId, String conversationId, Duration ttl) {
        redisTemplate.opsForValue().set(activeConversationKey(userId), conversationId, ttl);
    }

    public Optional<String> findActiveConversationId(Long userId) {
        return Optional.ofNullable(redisTemplate.opsForValue().get(activeConversationKey(userId)));
    }

    public void save(RedisConversationMemory memory, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(
                    conversationMemoryKey(memory.getConversationId()),
                    objectMapper.writeValueAsString(memory),
                    ttl
            );
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Serialize Redis conversation memory failed", exception);
        }
    }

    public Optional<RedisConversationMemory> findByConversationId(String conversationId) {
        String value = redisTemplate.opsForValue().get(conversationMemoryKey(conversationId));
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(value, RedisConversationMemory.class));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Deserialize Redis conversation memory failed", exception);
        }
    }

    private String activeConversationKey(Long userId) {
        return ACTIVE_CONVERSATION_KEY_PREFIX + userId;
    }

    private String conversationMemoryKey(String conversationId) {
        return CONVERSATION_MEMORY_KEY_PREFIX + conversationId;
    }
}
