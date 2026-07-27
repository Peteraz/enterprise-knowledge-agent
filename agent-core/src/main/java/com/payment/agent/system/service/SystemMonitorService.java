package com.payment.agent.system.service;

import com.payment.agent.system.api.response.ConnectionStatusResponse;
import com.payment.agent.system.api.response.DashboardMetricsResponse;
import com.payment.agent.system.api.response.RuntimeSettingsResponse;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Read-only system monitoring service.
 */
public interface SystemMonitorService {

    DashboardMetricsResponse getDashboardMetrics(Long spaceId);

    RuntimeSettingsResponse getRuntimeSettings();

    ConnectionStatusResponse testConnections();
}
