package com.payment.agent.user.mapper;

import com.payment.agent.user.domain.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Payment Agent Team
 * @description User-role mapper.
 * @since 0.0.1
 */
@Mapper
public interface SysUserRoleMapper {
    int insert(SysUserRole userRole);
}
