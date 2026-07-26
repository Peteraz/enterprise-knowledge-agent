package com.payment.agent.system.api.response;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Runtime model and retrieval settings response.
 */
public record RuntimeSettingsResponse(
        String chatModel,
        String embeddingModel,
        Double temperature,
        Double topP,
        Integer topK,
        Integer embeddingDimensions,
        String redisStatus,
        String elasticsearchStatus,
        String mysqlStatus
) {
}
