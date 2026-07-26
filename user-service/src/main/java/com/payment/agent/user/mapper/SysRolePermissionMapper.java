package com.payment.agent.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.user.domain.entity.SysRolePermission;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Role-permission mapper.
 */
@Mapper
public interface SysRolePermissionMapper extends BaseMapper<SysRolePermission> {
}
