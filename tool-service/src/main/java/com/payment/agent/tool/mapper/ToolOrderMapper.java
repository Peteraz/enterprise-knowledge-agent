package com.payment.agent.tool.mapper;

import com.payment.agent.tool.domain.entity.ToolOrderEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：订单工具数据访问。
 */
@Mapper
public interface ToolOrderMapper {

    /**
     * 按订单号查询启用中的订单工具数据。
     */
    ToolOrderEntity selectActiveByOrderNo(@Param("orderNo") String orderNo);
}
