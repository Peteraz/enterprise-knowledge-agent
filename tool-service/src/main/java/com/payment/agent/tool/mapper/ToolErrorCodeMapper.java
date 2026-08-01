package com.payment.agent.tool.mapper;

import com.payment.agent.tool.domain.entity.ToolErrorCodeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @since 0.0.1
 * @description 错误码工具数据访问。
 */
@Mapper
public interface ToolErrorCodeMapper {

    /**
     * 按错误码查询启用中的错误码工具数据。
     */
    ToolErrorCodeEntity selectActiveByErrorCode(@Param("errorCode") String errorCode);
}
