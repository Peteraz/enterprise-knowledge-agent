package com.payment.agent.system.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.system.api.response.ConnectionStatusResponse;
import com.payment.agent.system.api.response.DashboardMetricsResponse;
import com.payment.agent.system.api.response.RuntimeSettingsResponse;
import com.payment.agent.system.service.SystemMonitorService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统接口控制器。
 */
@RestController
public class SystemController {

    private final SystemMonitorService systemMonitorService;

    public SystemController(SystemMonitorService systemMonitorService) {
        this.systemMonitorService = systemMonitorService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/system/dashboard")
    public ApiResult<DashboardMetricsResponse> dashboard(@RequestParam(required = false) Long spaceId) {
        // 只有管理员可以查询全局指标或指定空间的指标。
        return ApiResult.success(systemMonitorService.getDashboardMetrics(spaceId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/system/settings")
    public ApiResult<RuntimeSettingsResponse> settings() {
        return ApiResult.success(systemMonitorService.getRuntimeSettings());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/system/connections")
    public ApiResult<ConnectionStatusResponse> connections() {
        return ApiResult.success(systemMonitorService.testConnections());
    }
}
