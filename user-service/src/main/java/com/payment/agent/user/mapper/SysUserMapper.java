package com.payment.agent.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.payment.agent.user.domain.entity.SysUser;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description User mapper.
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("""
            select r.role_code
            from sys_role r
            inner join sys_user_role ur on ur.role_id = r.id and ur.deleted = 0
            where ur.user_id = #{userId}
              and r.status = 1
              and r.deleted = 0
            """)
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    @Select("""
            select distinct p.permission_code
            from sys_permission p
            inner join sys_role_permission rp on rp.permission_id = p.id and rp.deleted = 0
            inner join sys_user_role ur on ur.role_id = rp.role_id and ur.deleted = 0
            where ur.user_id = #{userId}
              and p.status = 1
              and p.deleted = 0
            """)
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);
}
