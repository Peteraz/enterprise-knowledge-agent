package com.payment.agent.knowledge.domain.entity;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * @author Payment Agent Team
 * @description Knowledge document metadata.
 * @since 0.0.1
 */
@Data
public class KbDocument {

    /**
     * 文档主键。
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

    private Long spaceId;

    private String title;

    private String fileName;

    private String fileType;

    private Long fileSize;

    private String contentHash;

    private Integer chunkCount;

    private String tags;

    private Integer status;

    private String errorMessage;

}
