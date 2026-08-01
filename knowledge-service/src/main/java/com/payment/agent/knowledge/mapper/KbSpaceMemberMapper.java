package com.payment.agent.knowledge.mapper;

import com.payment.agent.knowledge.domain.entity.KbSpaceMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 知识空间成员关系 Mapper。
 */
@Mapper
public interface KbSpaceMemberMapper {
    KbSpaceMember selectActiveByUserIdAndSpaceId(@Param("userId") Long userId, @Param("spaceId") Long spaceId);
}
