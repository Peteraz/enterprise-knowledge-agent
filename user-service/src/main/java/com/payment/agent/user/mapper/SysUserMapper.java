package com.payment.agent.user.mapper;

import com.payment.agent.user.domain.entity.SysUser;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author Payment Agent Team
 * @description 系统用户数据访问接口。
 * @since 0.0.1
 */
@Mapper
public interface SysUserMapper {

    /**
     * 按用户名查询未删除用户。
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 按主键查询未删除用户。
     */
    SysUser selectById(@Param("id") Long id);

    /**
     * 新增系统用户。
     */
    int insert(SysUser user);

    /**
     * 查询用户拥有的角色编码。
     */
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户拥有的权限编码。
     */
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);
}
