package com.payment.agent.user.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.user.api.request.LoginRequest;
import com.payment.agent.user.api.request.RegisterRequest;
import com.payment.agent.user.api.response.TokenResponse;
import com.payment.agent.user.domain.entity.SysRole;
import com.payment.agent.user.domain.entity.SysUser;
import com.payment.agent.user.domain.entity.SysUserRole;
import com.payment.agent.user.mapper.SysRoleMapper;
import com.payment.agent.user.mapper.SysUserMapper;
import com.payment.agent.user.mapper.SysUserRoleMapper;
import com.payment.agent.user.security.JwtTokenService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Unit tests for authentication service.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private SysUserMapper sysUserMapper;

    @Mock
    private SysRoleMapper sysRoleMapper;

    @Mock
    private SysUserRoleMapper sysUserRoleMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenService jwtTokenService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerShouldCreateUserAndBindDefaultOperatorRole() {
        SysRole operatorRole = new SysRole();
        operatorRole.setId(1002L);
        operatorRole.setRoleCode("OPERATOR");
        operatorRole.setStatus(1);

        when(sysUserMapper.selectOne(any())).thenReturn(null);
        when(sysRoleMapper.selectOne(any())).thenReturn(operatorRole);
        when(passwordEncoder.encode("password123")).thenReturn("bcrypt-hash");
        when(sysUserMapper.insert(any(SysUser.class))).thenAnswer(invocation -> {
            SysUser user = invocation.getArgument(0);
            user.setId(10L);
            return 1;
        });
        when(sysUserRoleMapper.insert(any(SysUserRole.class))).thenReturn(1);
        when(sysUserMapper.selectById(10L)).thenAnswer(invocation -> {
            SysUser user = new SysUser();
            user.setId(10L);
            user.setUsername("alice");
            user.setDisplayName("Alice");
            user.setStatus(1);
            return user;
        });
        when(sysUserMapper.selectRoleCodesByUserId(10L)).thenReturn(List.of("OPERATOR"));
        when(sysUserMapper.selectPermissionCodesByUserId(10L)).thenReturn(List.of("chat:use", "order:read"));

        var response = authService.register(new RegisterRequest(
                "alice",
                "password123",
                "Alice",
                "alice@example.com",
                null
        ));

        assertEquals(10L, response.userId());
        assertEquals(List.of("OPERATOR"), response.roles());
        verify(sysUserRoleMapper).insert(any(SysUserRole.class));
    }

    @Test
    void registerShouldRejectDuplicateUsername() {
        when(sysUserMapper.selectOne(any())).thenReturn(new SysUser());

        RegisterRequest request = new RegisterRequest(
                "alice",
                "password123",
                "Alice",
                "alice@example.com",
                "OPERATOR"
        );

        assertThrows(BusinessException.class, () -> authService.register(request));
    }

    @Test
    void loginShouldIssueTokenWhenPasswordMatches() {
        SysUser user = new SysUser();
        user.setId(10L);
        user.setUsername("alice");
        user.setPasswordHash("bcrypt-hash");
        user.setStatus(1);

        TokenResponse tokenResponse = new TokenResponse("Bearer", "jwt-token", Instant.now().plusSeconds(3600));

        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("password123", "bcrypt-hash")).thenReturn(true);
        when(jwtTokenService.issueToken(10L, "alice")).thenReturn(tokenResponse);

        TokenResponse response = authService.login(new LoginRequest("alice", "password123"));

        assertNotNull(response);
        assertEquals("jwt-token", response.accessToken());
    }

    @Test
    void loginShouldRejectWrongPassword() {
        SysUser user = new SysUser();
        user.setId(10L);
        user.setUsername("alice");
        user.setPasswordHash("bcrypt-hash");
        user.setStatus(1);

        when(sysUserMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("bad-password", "bcrypt-hash")).thenReturn(false);

        assertThrows(BusinessException.class, () -> authService.login(new LoginRequest("alice", "bad-password")));
    }
}
