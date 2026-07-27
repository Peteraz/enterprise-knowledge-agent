package com.payment.agent.memory.service;

import com.payment.agent.memory.entity.ConversationEntity;
import com.payment.agent.memory.entity.MessageEntity;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description MySQL-backed long-term Agent memory service contract.
 */
public interface LongTermMemoryService {

    ConversationEntity createConversation(Long userId, String title);

    List<ConversationEntity> listConversations(Long userId, String keyword);

    ConversationEntity getConversation(Long userId, Long conversationId);

    MessageEntity saveUserMessage(Long conversationId, String content, Integer tokenCount);

    MessageEntity saveAssistantMessage(Long conversationId, String content, Integer tokenCount);

    List<MessageEntity> listHistoryMessages(Long conversationId);

    List<MessageEntity> listHistoryMessages(Long userId, Long conversationId);

    void deleteConversation(Long userId, Long conversationId);
}
