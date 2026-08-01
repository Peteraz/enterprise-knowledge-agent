package com.payment.agent.memory.mapper;

import com.payment.agent.memory.entity.ConversationEntity;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author Payment Agent Team
 * @description Agent 会话数据访问接口。
 * @since 0.0.1
 */
@Mapper
public interface ConversationMapper {

    /**
     * 新增会话。
     */
    int insert(ConversationEntity conversation);

    /**
     * 查询用户可见的活跃会话，可按标题关键字筛选。
     */
    List<ConversationEntity> selectActiveByUserId(
            @Param("userId") Long userId,
            @Param("keyword") String keyword
    );

    /**
     * 按会话主键查询会话。
     */
    ConversationEntity selectById(@Param("id") Long id);

    /**
     * 更新会话状态与更新时间。
     */
    int updateStatusById(
            @Param("id") Long id,
            @Param("status") Integer status,
            @Param("updatedTime") LocalDateTime updatedTime
    );

    /**
     * 仅刷新会话更新时间。
     */
    int touchUpdatedTime(@Param("id") Long id, @Param("updatedTime") LocalDateTime updatedTime);
}
