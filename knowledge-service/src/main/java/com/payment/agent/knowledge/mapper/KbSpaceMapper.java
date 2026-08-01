package com.payment.agent.knowledge.mapper;

import com.payment.agent.knowledge.domain.entity.KbSpace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author Payment Agent Team
 * @description Knowledge space mapper.
 * @since 0.0.1
 */
@Mapper
public interface KbSpaceMapper {
    KbSpace selectById(@Param("id") Long id);

    int insert(KbSpace space);

    int update(KbSpace space);

    List<KbSpace> selectAccessibleByUserId(@Param("userId") Long userId);

    /** 统计启用且未删除的知识空间数量。 */
    Long countActive();
}
