package com.payment.agent.memory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.memory.entity.ConversationEntity;
import com.payment.agent.memory.entity.MessageEntity;
import com.payment.agent.memory.mapper.ConversationMapper;
import com.payment.agent.memory.mapper.MessageMapper;
import com.payment.agent.memory.service.LongTermMemoryService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description 基于 MySQL 的长期记忆服务，保存完整 Conversation 和 Message 历史。
 */
@Service
public class MySqlLongTermMemoryServiceImpl implements LongTermMemoryService {

    private static final int ACTIVE_STATUS = 1;
    private static final int ARCHIVED_STATUS = 2;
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
        // 长期会话是完整聊天历史的根记录，后续用户消息和 AI 回复都归属到该会话。
        ConversationEntity conversation = new ConversationEntity();
        conversation.setUserId(userId);
        conversation.setTitle(StringUtils.hasText(title) ? title : DEFAULT_TITLE);
        conversation.setStatus(ACTIVE_STATUS);
        conversationMapper.insert(conversation);
        return conversation;
    }

    @Override
    public List<ConversationEntity> listConversations(Long userId, String keyword) {
        Objects.requireNonNull(userId, "userId is required");
        LambdaQueryWrapper<ConversationEntity> wrapper = new LambdaQueryWrapper<ConversationEntity>()
                .eq(ConversationEntity::getUserId, userId)
                .eq(ConversationEntity::getStatus, ACTIVE_STATUS)
                .orderByDesc(ConversationEntity::getUpdatedTime)
                .orderByDesc(ConversationEntity::getId);
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ConversationEntity::getTitle, keyword.trim());
        }
        return conversationMapper.selectList(wrapper);
    }

    @Override
    public ConversationEntity getConversation(Long userId, Long conversationId) {
        Objects.requireNonNull(userId, "userId is required");
        Objects.requireNonNull(conversationId, "conversationId is required");
        ConversationEntity conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !Objects.equals(conversation.getUserId(), userId)
                || !Objects.equals(conversation.getStatus(), ACTIVE_STATUS)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Conversation not found: " + conversationId);
        }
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

    @Override
    public List<MessageEntity> listHistoryMessages(Long userId, Long conversationId) {
        getConversation(userId, conversationId);
        return listHistoryMessages(conversationId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConversation(Long userId, Long conversationId) {
        getConversation(userId, conversationId);
        ConversationEntity conversation = new ConversationEntity();
        conversation.setId(conversationId);
        conversation.setStatus(ARCHIVED_STATUS);
        conversation.setUpdatedTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);
    }

    private MessageEntity saveMessage(Long conversationId, String role, String content, Integer tokenCount) {
        Objects.requireNonNull(conversationId, "conversationId is required");
        if (!StringUtils.hasText(content)) {
            throw new IllegalArgumentException("content is required");
        }
        // MySQL 保存完整原文和 token 估算值，便于历史回放、审计和后续成本统计。
        MessageEntity message = new MessageEntity();
        message.setConversationId(conversationId);
        message.setRole(role);
        message.setContent(content);
        message.setTokenCount(normalizeTokenCount(tokenCount));
        messageMapper.insert(message);
        touchConversation(conversationId);
        return message;
    }

    private void touchConversation(Long conversationId) {
        ConversationEntity conversation = new ConversationEntity();
        conversation.setId(conversationId);
        conversation.setUpdatedTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);
    }

    private Integer normalizeTokenCount(Integer tokenCount) {
        return tokenCount == null || tokenCount < 0 ? 0 : tokenCount;
    }
}
