package com.payment.agent.memory.entity;

import com.payment.agent.memory.dto.MemoryMessageDto;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Redis short-term conversation memory snapshot.
 */
public class RedisConversationMemory {

    private String conversationId;
    private Long userId;
    private Long spaceId;
    private String summary;
    private List<MemoryMessageDto> recentMessages = new ArrayList<>();
    private String updatedTime;

    public RedisConversationMemory() {
    }

    public RedisConversationMemory(
            String conversationId,
            Long userId,
            Long spaceId,
            String summary,
            List<MemoryMessageDto> recentMessages,
            String updatedTime
    ) {
        this.conversationId = conversationId;
        this.userId = userId;
        this.spaceId = spaceId;
        this.summary = summary;
        this.recentMessages = recentMessages == null ? new ArrayList<>() : new ArrayList<>(recentMessages);
        this.updatedTime = updatedTime;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(Long spaceId) {
        this.spaceId = spaceId;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public List<MemoryMessageDto> getRecentMessages() {
        return recentMessages;
    }

    public void setRecentMessages(List<MemoryMessageDto> recentMessages) {
        this.recentMessages = recentMessages == null ? new ArrayList<>() : new ArrayList<>(recentMessages);
    }

    public String getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(String updatedTime) {
        this.updatedTime = updatedTime;
    }
}
