package com.payment.agent.knowledge.mapper;

import com.payment.agent.knowledge.domain.entity.KbDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Payment Agent Team
 * @description 知识文档数据访问接口。
 * @since 0.0.1
 */
@Mapper
public interface KbDocumentMapper {
    /**
     * 按主键查询未删除文档。
     */
    KbDocument selectById(@Param("id") Long id);

    /**
     * 按知识空间查询文档，空间为空时查询全部。
     */
    List<KbDocument> selectBySpaceId(@Param("spaceId") Long spaceId);

    /**
     * 新增文档。
     */
    int insert(KbDocument document);

    /**
     * 更新文档处理状态。
     */
    int update(KbDocument document);

    /**
     * 逻辑删除文档。
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计文档数量。
     */
    Long countBySpaceId(@Param("spaceId") Long spaceId);
}
