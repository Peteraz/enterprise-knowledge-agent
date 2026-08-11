package com.payment.agent.system.service;

import com.payment.agent.system.api.response.ConnectionStatusResponse;
import com.payment.agent.system.api.response.DashboardMetricsResponse;
import com.payment.agent.system.api.response.RuntimeSettingsResponse;

/**
 * 系统监控服务接口。
 */
public interface SystemMonitorService {

    DashboardMetricsResponse getDashboardMetrics(Long spaceId);

    RuntimeSettingsResponse getRuntimeSettings();

    ConnectionStatusResponse testConnections();
}
