package com.payment.agent.system.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * 系统监控接口权限单元测试。
 */
class SystemControllerSecurityTest {

    @Test
    void allSystemMonitoringEndpointsShouldRequireAdministratorRole() throws NoSuchMethodException {
        assertAdministratorOnly(SystemController.class.getMethod("dashboard", Long.class));
        assertAdministratorOnly(SystemController.class.getMethod("settings"));
        assertAdministratorOnly(SystemController.class.getMethod("connections"));
    }

    private void assertAdministratorOnly(Method method) {
        PreAuthorize annotation = method.getAnnotation(PreAuthorize.class);
        assertEquals("hasRole('ADMIN')", annotation.value());
    }
}
