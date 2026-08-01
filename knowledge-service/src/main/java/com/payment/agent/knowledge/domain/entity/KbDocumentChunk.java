package com.payment.agent.knowledge.domain.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * @author Payment Agent Team
 * @description Knowledge document chunk metadata and text.
 * @since 0.0.1
 */
@Data
public class KbDocumentChunk {

    /**
     * 分片主键。
     */
    private Long id;
    /**
     * 创建时间。
     */
    private LocalDateTime createdTime;
    /**
     * 更新时间。
     */
    private LocalDateTime updatedTime;
    /**
     * 创建人主键。
     */
    private Long createdBy;
    /**
     * 更新人主键。
     */
    private Long updatedBy;
    /**
     * 逻辑删除标记。
     */
    private Integer deleted;

    private Long documentId;

    private Long spaceId;

    private Integer chunkIndex;

    private String content;

    private Integer tokenEstimate;

    private Integer status;

}
