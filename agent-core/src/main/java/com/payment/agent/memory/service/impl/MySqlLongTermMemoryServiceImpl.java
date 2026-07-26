package com.payment.agent.memory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.payment.agent.memory.entity.ConversationEntity;
import com.payment.agent.memory.entity.MessageEntity;
import com.payment.agent.memory.mapper.ConversationMapper;
import com.payment.agent.memory.mapper.MessageMapper;
import com.payment.agent.memory.service.LongTermMemoryService;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description MySQL-backed long-term Agent memory service.
 */
@Service
public class MySqlLongTermMemoryServiceImpl implements LongTermMemoryService {

    private static final int ACTIVE_STATUS = 1;
    private static final String USER_ROLE = "USER";
    private static final String ASSISTANT_ROLE = "ASSISTANT";
    private static final String DEFAULT_TITLE = "New conversation";

    private final ConversationMapper conversationMapper;
    private final MessageMapper messageMapper;

    public MySqlLongTermMemoryServiceImpl(ConversationMapper conversationMapper, MessageMapper messageMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConversationEntity createConversation(Long userId, String title) {
        Objects.requireNonNull(userId, "userId is required");
        ConversationEntity conversation = new ConversationEntity();
        conversation.setUserId(userId);
        conversation.setTitle(StringUtils.hasText(title) ? title : DEFAULT_TITLE);
        conversation.setStatus(ACTIVE_STATUS);
        conversationMapper.insert(conversation);
        return conversation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageEntity saveUserMessage(Long conversationId, String content, Integer tokenCount) {
        return saveMessage(conversationId, USER_ROLE, content, tokenCount);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageEntity saveAssistantMessage(Long conversationId, String content, Integer tokenCount) {
        return saveMessage(conversationId, ASSISTANT_ROLE, content, tokenCount);
    }

    @Override
    public List<MessageEntity> listHistoryMessages(Long conversationId) {
        Objects.requireNonNull(conversationId, "conversationId is required");
        return messageMapper.selectList(new LambdaQueryWrapper<MessageEntity>()
                .eq(MessageEntity::getConversationId, conversationId)
                .orderByAsc(MessageEntity::getCreatedTime)
                .orderByAsc(MessageEntity::getId));
    }

    private MessageEntity saveMessage(Long conversationId, String role, String content, Integer tokenCount) {
        Objects.requireNonNull(conversationId, "conversationId is required");
        if (!StringUtils.hasText(content)) {
            throw new IllegalArgumentException("content is required");
        }
        MessageEntity message = new MessageEntity();
        message.setConversationId(conversationId);
        message.setRole(role);
        message.setContent(content);
        message.setTokenCount(normalizeTokenCount(tokenCount));
        messageMapper.insert(message);
        return message;
    }

    private Integer normalizeTokenCount(Integer tokenCount) {
        return tokenCount == null || tokenCount < 0 ? 0 : tokenCount;
    }
}
