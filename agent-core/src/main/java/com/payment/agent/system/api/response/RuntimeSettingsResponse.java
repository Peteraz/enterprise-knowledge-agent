package com.payment.agent.system.api.response;

/**
 * 运行时设置响应参数。
 */
public class RuntimeSettingsResponse {

    private final String chatModel;
    private final String embeddingModel;
    private final Double temperature;
    private final Double topP;
    private final Integer topK;
    private final Integer embeddingDimensions;
    private final String redisStatus;
    private final String elasticsearchStatus;
    private final String mysqlStatus;

    public RuntimeSettingsResponse(String chatModel, String embeddingModel, Double temperature, Double topP,
                                   Integer topK, Integer embeddingDimensions, String redisStatus,
                                   String elasticsearchStatus, String mysqlStatus) {
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
        this.temperature = temperature;
        this.topP = topP;
        this.topK = topK;
        this.embeddingDimensions = embeddingDimensions;
        this.redisStatus = redisStatus;
        this.elasticsearchStatus = elasticsearchStatus;
        this.mysqlStatus = mysqlStatus;
    }

    public String getChatModel() { return chatModel; }
    public String getEmbeddingModel() { return embeddingModel; }
    public Double getTemperature() { return temperature; }
    public Double getTopP() { return topP; }
    public Integer getTopK() { return topK; }
    public Integer getEmbeddingDimensions() { return embeddingDimensions; }
    public String getRedisStatus() { return redisStatus; }
    public String getElasticsearchStatus() { return elasticsearchStatus; }
    public String getMysqlStatus() { return mysqlStatus; }
}
