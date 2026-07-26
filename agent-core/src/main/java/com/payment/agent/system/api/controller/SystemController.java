package com.payment.agent.system.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.system.api.response.ConnectionStatusResponse;
import com.payment.agent.system.api.response.DashboardMetricsResponse;
import com.payment.agent.system.api.response.RuntimeSettingsResponse;
import com.payment.agent.system.service.SystemMonitorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Read-only system monitoring APIs for the management UI.
 */
@RestController
public class SystemController {

    private final SystemMonitorService systemMonitorService;

    public SystemController(SystemMonitorService systemMonitorService) {
        this.systemMonitorService = systemMonitorService;
    }

    @GetMapping("/system/dashboard")
    public ApiResult<DashboardMetricsResponse> dashboard() {
        return ApiResult.success(systemMonitorService.getDashboardMetrics());
    }

    @GetMapping("/system/settings")
    public ApiResult<RuntimeSettingsResponse> settings() {
        return ApiResult.success(systemMonitorService.getRuntimeSettings());
    }

    @GetMapping("/system/connections")
    public ApiResult<ConnectionStatusResponse> connections() {
        return ApiResult.success(systemMonitorService.testConnections());
    }
}
