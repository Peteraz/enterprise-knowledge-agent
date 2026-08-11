package com.payment.agent.memory.entity;

import com.payment.agent.memory.dto.MemoryMessageDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * Redis 会话记忆数据模型。
 */
@Data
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

    public List<MemoryMessageDto> getRecentMessages() {
        return recentMessages;
    }

    public void setRecentMessages(List<MemoryMessageDto> recentMessages) {
        this.recentMessages = recentMessages == null ? new ArrayList<>() : new ArrayList<>(recentMessages);
    }

}
