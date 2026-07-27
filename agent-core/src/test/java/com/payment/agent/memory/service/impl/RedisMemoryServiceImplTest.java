package com.payment.agent.memory.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payment.agent.memory.dto.MemoryMessageDto;
import com.payment.agent.memory.entity.RedisConversationMemory;
import com.payment.agent.memory.repository.RedisConversationMemoryRepository;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Unit tests for Redis short-term memory service.
 */
@ExtendWith(MockitoExtension.class)
class RedisMemoryServiceImplTest {

    @Mock
    private RedisConversationMemoryRepository memoryRepository;

    @Test
    void saveUserMessageShouldAppendMessageAndRefreshTtl() {
        Duration ttl = Duration.ofHours(24);
        RedisMemoryServiceImpl memoryService = new RedisMemoryServiceImpl(memoryRepository, ttl, 3);
        when(memoryRepository.findByConversationId("conv-1")).thenReturn(Optional.of(new RedisConversationMemory(
                "conv-1",
                1001L,
                1L,
                null,
                List.of(
                        new MemoryMessageDto("USER", "m1", "t1"),
                        new MemoryMessageDto("ASSISTANT", "m2", "t2"),
                        new MemoryMessageDto("USER", "m3", "t3")
                ),
                "t3"
        )));

        memoryService.saveUserMessage(1001L, 1L, "conv-1", "m4");

        ArgumentCaptor<RedisConversationMemory> memoryCaptor = ArgumentCaptor.forClass(RedisConversationMemory.class);
        verify(memoryRepository).save(memoryCaptor.capture(), eq(ttl));
        verify(memoryRepository).saveActiveConversationId(1001L, "conv-1", ttl);
        assertEquals(List.of("m2", "m3", "m4"), memoryCaptor.getValue().getRecentMessages().stream()
                .map(MemoryMessageDto::content)
                .toList());
    }

    @Test
    void getRecentContextShouldReturnLastTwoMessagesPerRound() {
        RedisMemoryServiceImpl memoryService = new RedisMemoryServiceImpl(memoryRepository, Duration.ofHours(24), 20);
        when(memoryRepository.findByConversationId("conv-1")).thenReturn(Optional.of(new RedisConversationMemory(
                "conv-1",
                1001L,
                1L,
                null,
                List.of(
                        new MemoryMessageDto("USER", "m1", "t1"),
                        new MemoryMessageDto("ASSISTANT", "m2", "t2"),
                        new MemoryMessageDto("USER", "m3", "t3"),
                        new MemoryMessageDto("ASSISTANT", "m4", "t4"),
                        new MemoryMessageDto("USER", "m5", "t5")
                ),
                "t5"
        )));

        List<MemoryMessageDto> messages = memoryService.getRecentContext("conv-1", 2);

        assertEquals(List.of("m2", "m3", "m4", "m5"), messages.stream()
                .map(MemoryMessageDto::content)
                .toList());
    }

    @Test
    void saveUserMessageShouldCreateMemoryWhenMissing() {
        RedisMemoryServiceImpl memoryService = new RedisMemoryServiceImpl(memoryRepository, Duration.ofHours(24), 20);
        when(memoryRepository.findByConversationId("conv-1")).thenReturn(Optional.empty());

        memoryService.saveUserMessage(1001L, 1L, "conv-1", "hello");

        verify(memoryRepository).save(any(RedisConversationMemory.class), eq(Duration.ofHours(24)));
    }

    @Test
    void saveAssistantMessageShouldAppendAssistantRole() {
        RedisMemoryServiceImpl memoryService = new RedisMemoryServiceImpl(memoryRepository, Duration.ofHours(24), 20);
        when(memoryRepository.findByConversationId("conv-1")).thenReturn(Optional.empty());

        memoryService.saveAssistantMessage(1001L, 1L, "conv-1", "answer");

        ArgumentCaptor<RedisConversationMemory> memoryCaptor = ArgumentCaptor.forClass(RedisConversationMemory.class);
        verify(memoryRepository).save(memoryCaptor.capture(), eq(Duration.ofHours(24)));
        assertEquals("ASSISTANT", memoryCaptor.getValue().getRecentMessages().get(0).role());
        assertEquals("answer", memoryCaptor.getValue().getRecentMessages().get(0).content());
    }
}
