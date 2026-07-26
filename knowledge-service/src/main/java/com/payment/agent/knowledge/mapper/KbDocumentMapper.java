package com.payment.agent.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.knowledge.domain.entity.KbDocument;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Knowledge document mapper.
 */
@Mapper
public interface KbDocumentMapper extends BaseMapper<KbDocument> {
}
