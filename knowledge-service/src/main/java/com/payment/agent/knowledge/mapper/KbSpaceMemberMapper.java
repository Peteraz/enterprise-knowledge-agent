package com.payment.agent.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.knowledge.domain.entity.KbSpaceMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识空间成员关系 Mapper。
 */
@Mapper
public interface KbSpaceMemberMapper extends BaseMapper<KbSpaceMember> {
}
