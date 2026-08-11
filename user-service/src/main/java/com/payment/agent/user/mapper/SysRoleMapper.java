package com.payment.agent.user.mapper;

import com.payment.agent.user.domain.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 系统角色数据访问接口。
 */
@Mapper
public interface SysRoleMapper {
    SysRole selectActiveByRoleCode(@Param("roleCode") String roleCode);
}
