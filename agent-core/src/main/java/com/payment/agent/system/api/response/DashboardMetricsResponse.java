package com.payment.agent.system.api.response;

import java.util.List;

/**
 * 仪表盘指标响应参数。
 */
public class DashboardMetricsResponse {

    private final String scope;
    private final String spaceId;
    private final Long knowledgeBaseCount;
    private final Long documentCount;
    private final Long chunkCount;
    private final Long embeddingCount;
    private final Long agentCallCount;
    private final Long toolCallCount;
    private final Long averageResponseTimeMs;
    private final Long tokenUsage;
    private final Long todayRequestCount;
    private final List<TrendPoint> recentSevenDayTrend;

    public DashboardMetricsResponse(String scope, String spaceId, Long knowledgeBaseCount, Long documentCount,
                                    Long chunkCount, Long embeddingCount, Long agentCallCount, Long toolCallCount,
                                    Long averageResponseTimeMs, Long tokenUsage, Long todayRequestCount,
                                    List<TrendPoint> recentSevenDayTrend) {
        this.scope = scope;
        this.spaceId = spaceId;
        this.knowledgeBaseCount = knowledgeBaseCount;
        this.documentCount = documentCount;
        this.chunkCount = chunkCount;
        this.embeddingCount = embeddingCount;
        this.agentCallCount = agentCallCount;
        this.toolCallCount = toolCallCount;
        this.averageResponseTimeMs = averageResponseTimeMs;
        this.tokenUsage = tokenUsage;
        this.todayRequestCount = todayRequestCount;
        this.recentSevenDayTrend = recentSevenDayTrend == null ? List.of() : List.copyOf(recentSevenDayTrend);
    }

    public String getScope() { return scope; }
    public String getSpaceId() { return spaceId; }
    public Long getKnowledgeBaseCount() { return knowledgeBaseCount; }
    public Long getDocumentCount() { return documentCount; }
    public Long getChunkCount() { return chunkCount; }
    public Long getEmbeddingCount() { return embeddingCount; }
    public Long getAgentCallCount() { return agentCallCount; }
    public Long getToolCallCount() { return toolCallCount; }
    public Long getAverageResponseTimeMs() { return averageResponseTimeMs; }
    public Long getTokenUsage() { return tokenUsage; }
    public Long getTodayRequestCount() { return todayRequestCount; }
    public List<TrendPoint> getRecentSevenDayTrend() { return recentSevenDayTrend; }

    /**
 * 仪表盘指标响应参数。
 */
    public static class TrendPoint {
        private final String date;
        private final Long requestCount;

        public TrendPoint(String date, Long requestCount) {
            this.date = date;
            this.requestCount = requestCount;
        }

        public String getDate() { return date; }
        public Long getRequestCount() { return requestCount; }
    }
}
