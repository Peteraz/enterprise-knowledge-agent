package com.payment.agent.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document chunk mapper.
 */
@Mapper
public interface KbDocumentChunkMapper extends BaseMapper<KbDocumentChunk> {
}
