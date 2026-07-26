package com.payment.agent.system.api.response;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Connection status response for runtime dependencies.
 */
public record ConnectionStatusResponse(
        ServiceStatus mysql,
        ServiceStatus redis,
        ServiceStatus elasticsearch
) {

    public record ServiceStatus(
            String name,
            String status,
            String message
    ) {
    }
}
