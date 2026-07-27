package com.payment.agent.knowledge.api.response;

import java.time.LocalDateTime;

/**
 * 知识空间响应对象，用于前端选择当前知识库范围。
 */
public record KnowledgeSpaceResponse(
        String id,
        String spaceName,
        String description,
        Integer status,
        LocalDateTime createdTime,
        LocalDateTime updatedTime
) {
}
