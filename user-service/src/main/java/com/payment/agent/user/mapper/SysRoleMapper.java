package com.payment.agent.user.mapper;

import com.payment.agent.user.domain.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author Payment Agent Team
 * @description Role mapper.
 * @since 0.0.1
 */
@Mapper
public interface SysRoleMapper {
    SysRole selectActiveByRoleCode(@Param("roleCode") String roleCode);
}
