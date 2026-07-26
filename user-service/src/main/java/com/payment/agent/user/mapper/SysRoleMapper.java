package com.payment.agent.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.user.domain.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Role mapper.
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
}
