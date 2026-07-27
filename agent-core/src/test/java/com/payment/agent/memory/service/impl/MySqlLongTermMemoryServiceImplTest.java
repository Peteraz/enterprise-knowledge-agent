package com.payment.agent.memory.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.memory.entity.ConversationEntity;
import com.payment.agent.memory.entity.MessageEntity;
import com.payment.agent.memory.mapper.ConversationMapper;
import com.payment.agent.memory.mapper.MessageMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Unit tests for MySQL long-term Agent memory service.
 */
@ExtendWith(MockitoExtension.class)
class MySqlLongTermMemoryServiceImplTest {

    @Mock
    private ConversationMapper conversationMapper;

    @Mock
    private MessageMapper messageMapper;

    @Test
    void createConversationShouldInsertActiveConversation() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );

        memoryService.createConversation(1001L, "Refund support");

        var captor = ArgumentCaptor.forClass(ConversationEntity.class);
        verify(conversationMapper).insert(captor.capture());
        assertEquals(1001L, captor.getValue().getUserId());
        assertEquals("Refund support", captor.getValue().getTitle());
        assertEquals(1, captor.getValue().getStatus());
    }

    @Test
    void saveUserMessageShouldInsertUserMessage() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );

        memoryService.saveUserMessage(2001L, "order 10086 refund failed", 12);

        var captor = ArgumentCaptor.forClass(MessageEntity.class);
        verify(messageMapper).insert(captor.capture());
        assertEquals(2001L, captor.getValue().getConversationId());
        assertEquals("USER", captor.getValue().getRole());
        assertEquals("order 10086 refund failed", captor.getValue().getContent());
        assertEquals(12, captor.getValue().getTokenCount());
    }

    @Test
    void saveAssistantMessageShouldNormalizeNegativeTokenCount() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );

        memoryService.saveAssistantMessage(2001L, "retry refund after recharge", -1);

        var captor = ArgumentCaptor.forClass(MessageEntity.class);
        verify(messageMapper).insert(captor.capture());
        assertEquals("ASSISTANT", captor.getValue().getRole());
        assertEquals(0, captor.getValue().getTokenCount());
    }

    @Test
    void listHistoryMessagesShouldReturnMapperResult() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );
        MessageEntity message = new MessageEntity();
        message.setContent("hello");
        when(messageMapper.selectList(any())).thenReturn(List.of(message));

        List<MessageEntity> messages = memoryService.listHistoryMessages(2001L);

        assertEquals(1, messages.size());
        assertEquals("hello", messages.get(0).getContent());
    }

    @Test
    void saveUserMessageShouldRejectBlankContent() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );

        assertThrows(IllegalArgumentException.class, () -> memoryService.saveUserMessage(2001L, " ", 0));
    }

    @Test
    void listConversationsShouldReturnUserActiveConversations() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );
        ConversationEntity conversation = new ConversationEntity();
        conversation.setId(2001L);
        conversation.setUserId(1001L);
        when(conversationMapper.selectList(any())).thenReturn(List.of(conversation));

        List<ConversationEntity> conversations = memoryService.listConversations(1001L, "refund");

        assertEquals(1, conversations.size());
        assertEquals(2001L, conversations.get(0).getId());
    }

    @Test
    void getConversationShouldRejectOtherUserConversation() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );
        ConversationEntity conversation = new ConversationEntity();
        conversation.setId(2001L);
        conversation.setUserId(9999L);
        conversation.setStatus(1);
        when(conversationMapper.selectById(2001L)).thenReturn(conversation);

        assertThrows(BusinessException.class, () -> memoryService.getConversation(1001L, 2001L));
    }

    @Test
    void deleteConversationShouldArchiveConversation() {
        MySqlLongTermMemoryServiceImpl memoryService = new MySqlLongTermMemoryServiceImpl(
                conversationMapper,
                messageMapper
        );
        ConversationEntity conversation = new ConversationEntity();
        conversation.setId(2001L);
        conversation.setUserId(1001L);
        conversation.setStatus(1);
        when(conversationMapper.selectById(2001L)).thenReturn(conversation);

        memoryService.deleteConversation(1001L, 2001L);

        var captor = ArgumentCaptor.forClass(ConversationEntity.class);
        verify(conversationMapper).updateById(captor.capture());
        assertEquals(2, captor.getValue().getStatus());
    }
}
