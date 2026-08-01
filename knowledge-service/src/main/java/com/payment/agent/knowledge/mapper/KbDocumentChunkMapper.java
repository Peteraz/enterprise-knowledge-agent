package com.payment.agent.knowledge.mapper;

import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Payment Agent Team
 * @description 知识文档分片数据访问接口。
 * @since 0.0.1
 */
@Mapper
public interface KbDocumentChunkMapper {
    /**
     * 按文档主键查询分片。
     */
    List<KbDocumentChunk> selectByDocumentId(@Param("documentId") Long documentId);

    /**
     * 新增文档分片。
     */
    int insert(KbDocumentChunk chunk);

    /**
     * 按文档主键逻辑删除分片。
     */
    int deleteByDocumentId(@Param("documentId") Long documentId);

    /**
     * 统计分片数量。
     */
    Long countBySpaceId(@Param("spaceId") Long spaceId);
}
