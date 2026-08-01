package com.payment.agent.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.user.api.request.LoginRequest;
import com.payment.agent.user.api.request.RegisterRequest;
import com.payment.agent.user.api.response.TokenResponse;
import com.payment.agent.user.api.response.UserProfileResponse;
import com.payment.agent.user.domain.entity.SysRole;
import com.payment.agent.user.domain.entity.SysUser;
import com.payment.agent.user.domain.entity.SysUserRole;
import com.payment.agent.user.domain.enums.RoleCode;
import com.payment.agent.user.domain.enums.UserStatus;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import com.payment.agent.user.mapper.SysRoleMapper;
import com.payment.agent.user.mapper.SysUserMapper;
import com.payment.agent.user.mapper.SysUserRoleMapper;
import com.payment.agent.user.security.JwtTokenService;
import com.payment.agent.user.service.AuthService;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Authentication application service implementation.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthServiceImpl(
            SysUserMapper sysUserMapper,
            SysRoleMapper sysRoleMapper,
            SysUserRoleMapper sysUserRoleMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService
    ) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserProfileResponse register(RegisterRequest request) {
        SysUser existingUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.username()));
        if (existingUser != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "Username already exists");
        }

        RoleCode roleCode = StringUtils.hasText(request.roleCode()) ? RoleCode.from(request.roleCode()) : RoleCode.OPERATOR;
        SysRole role = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, roleCode.name())
                .eq(SysRole::getStatus, 1));
        if (role == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Role is not initialized: " + roleCode.name());
        }

        SysUser user = new SysUser();
        user.setId(IdWorker.getId());
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName());
        user.setEmail(request.email());
        user.setStatus(UserStatus.ENABLED.getCode());
        sysUserMapper.insert(user);

        SysUserRole userRole = new SysUserRole();
        userRole.setId(IdWorker.getId());
        userRole.setUserId(user.getId());
        userRole.setRoleId(role.getId());
        sysUserRoleMapper.insert(userRole);

        return toProfile(loadAuthenticatedUser(user.getId()));
    }

    @Override
    public TokenResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.username()));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Invalid username or password");
        }
        if (!Integer.valueOf(UserStatus.ENABLED.getCode()).equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "User account is disabled");
        }
        return jwtTokenService.issueToken(user.getId(), user.getUsername());
    }

    @Override
    public void logout(String token) {
        jwtTokenService.revoke(token);
    }

    @Override
    public AuthenticatedUser loadAuthenticatedUser(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "User not found");
        }
        if (!Integer.valueOf(UserStatus.ENABLED.getCode()).equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "User account is disabled");
        }
        List<String> roleCodes = sysUserMapper.selectRoleCodesByUserId(userId);
        List<String> permissionCodes = sysUserMapper.selectPermissionCodesByUserId(userId);
        return new AuthenticatedUser(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                List.copyOf(roleCodes),
                List.copyOf(permissionCodes)
        );
    }

    private UserProfileResponse toProfile(AuthenticatedUser user) {
        return new UserProfileResponse(
                user.userId(),
                user.username(),
                user.displayName(),
                user.roleCodes(),
                user.permissionCodes()
        );
    }
}
