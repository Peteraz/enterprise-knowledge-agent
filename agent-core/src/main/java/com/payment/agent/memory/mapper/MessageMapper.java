package com.payment.agent.memory.mapper;

import com.payment.agent.memory.entity.MessageEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description MyBatis mapper for Agent messages.
 */
@Mapper
public interface MessageMapper {

    /**
     * 新增一条会话消息。
     *
     * @param message 待保存的消息实体
     * @return 受影响行数
     */
    int insert(MessageEntity message);

    /**
     * 按会话主键按时间正序查询历史消息。
     *
     * @param conversationId 会话主键
     * @return 历史消息列表
     */
    List<MessageEntity> selectByConversationId(@Param("conversationId") Long conversationId);

    /**
     * 统计全部消息数量。
     *
     * @return 消息总数
     */
    Long countAll();

    /**
     * 汇总全部消息消耗的 Token 数量。
     *
     * @return Token 总数
     */
    Long sumTokenCount();

    /**
     * 统计指定时间之后创建的消息数量。
     *
     * @param startTime 起始时间，包含该时间点
     * @return 消息数量
     */
    Long countCreatedSince(@Param("startTime") LocalDateTime startTime);

    /**
     * 统计指定时间范围内创建的消息数量。
     *
     * @param startTime 起始时间，包含该时间点
     * @param endTime 结束时间，不包含该时间点
     * @return 消息数量
     */
    Long countCreatedBetween(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}
