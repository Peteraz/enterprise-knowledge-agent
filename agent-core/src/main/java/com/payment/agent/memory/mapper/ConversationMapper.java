package com.payment.agent.memory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.memory.entity.ConversationEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description MyBatis Plus mapper for Agent conversations.
 */
@Mapper
public interface ConversationMapper extends BaseMapper<ConversationEntity> {
}
