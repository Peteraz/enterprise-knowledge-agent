package com.payment.agent.system.api.controller;

import com.payment.agent.common.api.ApiResult;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import com.payment.agent.system.api.response.ConnectionStatusResponse;
import com.payment.agent.system.api.response.DashboardMetricsResponse;
import com.payment.agent.system.api.response.RuntimeSettingsResponse;
import com.payment.agent.system.service.SystemMonitorService;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Read-only system monitoring APIs for the management UI.
 */
@RestController
public class SystemController {

    private final SystemMonitorService systemMonitorService;
    private final KnowledgeSpaceService knowledgeSpaceService;

    public SystemController(SystemMonitorService systemMonitorService, KnowledgeSpaceService knowledgeSpaceService) {
        this.systemMonitorService = systemMonitorService;
        this.knowledgeSpaceService = knowledgeSpaceService;
    }

    @GetMapping("/system/dashboard")
    public ApiResult<DashboardMetricsResponse> dashboard(
            @RequestParam(required = false) Long spaceId,
            Authentication authentication
    ) {
        if (spaceId != null) {
            knowledgeSpaceService.validateReadable(currentUserId(authentication), spaceId);
        }
        return ApiResult.success(systemMonitorService.getDashboardMetrics(spaceId));
    }

    @GetMapping("/system/settings")
    public ApiResult<RuntimeSettingsResponse> settings() {
        return ApiResult.success(systemMonitorService.getRuntimeSettings());
    }

    @GetMapping("/system/connections")
    public ApiResult<ConnectionStatusResponse> connections() {
        return ApiResult.success(systemMonitorService.testConnections());
    }

    private Long currentUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        return user.userId();
    }
}
