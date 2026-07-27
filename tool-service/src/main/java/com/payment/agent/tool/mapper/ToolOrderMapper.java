package com.payment.agent.tool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.tool.domain.entity.ToolOrderEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 订单工具数据访问。
 */
@Mapper
public interface ToolOrderMapper extends BaseMapper<ToolOrderEntity> {
}
