package com.payment.agent.system.api.response;

import java.util.List;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Dashboard metrics response for UI charts and KPI cards.
 */
public record DashboardMetricsResponse(
        String scope,
        String spaceId,
        Long knowledgeBaseCount,
        Long documentCount,
        Long chunkCount,
        Long embeddingCount,
        Long agentCallCount,
        Long toolCallCount,
        Long averageResponseTimeMs,
        Long tokenUsage,
        Long todayRequestCount,
        List<TrendPoint> recentSevenDayTrend
) {

    public record TrendPoint(
            String date,
            Long requestCount
    ) {
    }
}
