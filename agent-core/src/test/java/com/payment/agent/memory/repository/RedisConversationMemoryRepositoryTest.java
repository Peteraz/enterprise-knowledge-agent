package com.payment.agent.memory.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.agent.memory.dto.MemoryMessageDto;
import com.payment.agent.memory.entity.RedisConversationMemory;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Unit tests for Redis conversation memory operations.
 */
@ExtendWith(MockitoExtension.class)
class RedisConversationMemoryRepositoryTest {

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    private RedisConversationMemoryRepository repository;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        repository = new RedisConversationMemoryRepository(redisTemplate, new ObjectMapper());
    }

    @Test
    void saveShouldWriteConversationMemoryWithTtl() {
        Duration ttl = Duration.ofHours(24);
        RedisConversationMemory memory = new RedisConversationMemory(
                "conv-1",
                1001L,
                1L,
                null,
                List.of(new MemoryMessageDto("USER", "hello", "2026-07-26T10:00:00+08:00")),
                "2026-07-26T10:00:00+08:00"
        );

        repository.save(memory, ttl);

        verify(valueOperations).set(eq("agent:memory:conversation:conv-1"), eq("""
                {"conversationId":"conv-1","userId":1001,"spaceId":1,"summary":null,"recentMessages":[{"role":"USER","content":"hello","createdTime":"2026-07-26T10:00:00+08:00"}],"updatedTime":"2026-07-26T10:00:00+08:00"}"""), eq(ttl));
    }

    @Test
    void findByConversationIdShouldReadConversationMemory() {
        when(valueOperations.get("agent:memory:conversation:conv-1")).thenReturn("""
                {"conversationId":"conv-1","userId":1001,"spaceId":1,"summary":null,"recentMessages":[{"role":"USER","content":"hello","createdTime":"2026-07-26T10:00:00+08:00"}],"updatedTime":"2026-07-26T10:00:00+08:00"}""");

        var memory = repository.findByConversationId("conv-1");

        assertTrue(memory.isPresent());
        assertEquals("conv-1", memory.get().getConversationId());
        assertEquals(1, memory.get().getRecentMessages().size());
        assertEquals("hello", memory.get().getRecentMessages().get(0).content());
    }

    @Test
    void saveActiveConversationIdShouldWriteUserPointerWithTtl() {
        Duration ttl = Duration.ofHours(24);

        repository.saveActiveConversationId(1001L, "conv-1", ttl);

        verify(valueOperations).set("agent:conversation:1001", "conv-1", ttl);
    }
}
