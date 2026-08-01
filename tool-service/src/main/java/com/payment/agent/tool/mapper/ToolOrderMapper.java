package com.payment.agent.tool.mapper;

import com.payment.agent.tool.domain.entity.ToolOrderEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 订单工具数据访问。
 */
@Mapper
public interface ToolOrderMapper {

    /**
     * 按订单号查询启用中的订单工具数据。
     */
    ToolOrderEntity selectActiveByOrderNo(@Param("orderNo") String orderNo);
}
