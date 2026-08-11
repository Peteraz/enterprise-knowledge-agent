package com.payment.agent.user.mapper;

import com.payment.agent.user.domain.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统用户角色数据访问接口。
 */
@Mapper
public interface SysUserRoleMapper {
    int insert(SysUserRole userRole);
}
