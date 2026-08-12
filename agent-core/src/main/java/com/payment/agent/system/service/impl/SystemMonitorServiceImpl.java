package com.payment.agent.system.service.impl;

import com.payment.agent.knowledge.mapper.KbDocumentChunkMapper;
import com.payment.agent.knowledge.mapper.KbDocumentMapper;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.memory.mapper.MessageMapper;
import com.payment.agent.rag.config.RagProperties;
import com.payment.agent.system.api.response.ConnectionStatusResponse;
import com.payment.agent.system.api.response.DashboardMetricsResponse;
import com.payment.agent.system.api.response.RuntimeSettingsResponse;
import com.payment.agent.system.service.SystemMonitorService;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统监控服务实现。
 */
@Service
public class SystemMonitorServiceImpl implements SystemMonitorService {

    private static final Logger log = LoggerFactory.getLogger(SystemMonitorServiceImpl.class);
    private static final String UP = "UP";
    private static final String DOWN = "DOWN";
    private static final String CONNECTION_FAILED = "连接不可用";

    private final KbSpaceMapper kbSpaceMapper;
    private final KbDocumentMapper kbDocumentMapper;
    private final KbDocumentChunkMapper kbDocumentChunkMapper;
    private final MessageMapper messageMapper;
    private final DataSource dataSource;
    private final StringRedisTemplate redisTemplate;
    private final RestClient restClient;
    private final RagProperties ragProperties;
    private final String configuredChatModel;
    private final String configuredEmbeddingModel;
    private final Double temperature;
    private final Double topP;

    public SystemMonitorServiceImpl(
            KbSpaceMapper kbSpaceMapper,
            KbDocumentMapper kbDocumentMapper,
            KbDocumentChunkMapper kbDocumentChunkMapper,
            MessageMapper messageMapper,
            DataSource dataSource,
            StringRedisTemplate redisTemplate,
            RestClient restClient,
            RagProperties ragProperties,
            @Value("${spring.ai.openai.chat.options.model:gpt-4o-mini}") String configuredChatModel,
            @Value("${spring.ai.openai.embedding.options.model:text-embedding-3-small}") String configuredEmbeddingModel,
            @Value("${spring.ai.openai.chat.options.temperature:0.7}") Double temperature,
            @Value("${spring.ai.openai.chat.options.top-p:1.0}") Double topP
    ) {
        this.kbSpaceMapper = kbSpaceMapper;
        this.kbDocumentMapper = kbDocumentMapper;
        this.kbDocumentChunkMapper = kbDocumentChunkMapper;
        this.messageMapper = messageMapper;
        this.dataSource = dataSource;
        this.redisTemplate = redisTemplate;
        this.restClient = restClient;
        this.ragProperties = ragProperties;
        this.configuredChatModel = configuredChatModel;
        this.configuredEmbeddingModel = configuredEmbeddingModel;
        this.temperature = temperature;
        this.topP = topP;
    }

    @Override
    public DashboardMetricsResponse getDashboardMetrics(Long spaceId) {
        boolean scoped = spaceId != null;
        Long knowledgeBaseCount = scoped ? 1L : kbSpaceMapper.countActive();
        Long documentCount = kbDocumentMapper.countBySpaceId(spaceId);
        Long chunkCount = kbDocumentChunkMapper.countBySpaceId(spaceId);
        Long messageCount = messageMapper.countAll();
        Long tokenUsage = sumTokenUsage();
        Long todayRequestCount = countMessagesSince(LocalDate.now().atStartOfDay());
        return new DashboardMetricsResponse(
                scoped ? "SPACE" : "GLOBAL",
                scoped ? String.valueOf(spaceId) : null,
                knowledgeBaseCount,
                documentCount,
                chunkCount,
                chunkCount,
                messageCount,
                0L,
                0L,
                tokenUsage,
                todayRequestCount,
                buildSevenDayTrend()
        );
    }

    @Override
    public RuntimeSettingsResponse getRuntimeSettings() {
        ConnectionStatusResponse status = testConnections();
        return new RuntimeSettingsResponse(
                configuredChatModel,
                configuredEmbeddingModel,
                temperature,
                topP,
                ragProperties.getTopK(),
                ragProperties.getEmbeddingDimensions(),
                status.getRedis().getStatus(),
                status.getElasticsearch().getStatus(),
                status.getMysql().getStatus()
        );
    }

    @Override
    public ConnectionStatusResponse testConnections() {
        return new ConnectionStatusResponse(testMysql(), testRedis(), testElasticsearch());
    }

    private Long sumTokenUsage() {
        return messageMapper.sumTokenCount();
    }

    private Long countMessagesSince(LocalDateTime startTime) {
        return messageMapper.countCreatedSince(startTime);
    }

    private List<DashboardMetricsResponse.TrendPoint> buildSevenDayTrend() {
        List<DashboardMetricsResponse.TrendPoint> points = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int index = 6; index >= 0; index--) {
            LocalDate date = today.minusDays(index);
            Long count = messageMapper.countCreatedBetween(date.atStartOfDay(), date.plusDays(1).atStartOfDay());
            points.add(new DashboardMetricsResponse.TrendPoint(date.toString(), count));
        }
        return points;
    }

    private ConnectionStatusResponse.ServiceStatus testMysql() {
        try (Connection connection = dataSource.getConnection()) {
            return new ConnectionStatusResponse.ServiceStatus("MySQL", UP, connection.getMetaData().getURL());
        } catch (Exception exception) {
            log.warn("dependency_health_check_failed dependency=MySQL", exception);
            return new ConnectionStatusResponse.ServiceStatus("MySQL", DOWN, CONNECTION_FAILED);
        }
    }

    private ConnectionStatusResponse.ServiceStatus testRedis() {
        try {
            String pong = redisTemplate.getConnectionFactory().getConnection().ping();
            return new ConnectionStatusResponse.ServiceStatus("Redis", UP, pong);
        } catch (Exception exception) {
            log.warn("dependency_health_check_failed dependency=Redis", exception);
            return new ConnectionStatusResponse.ServiceStatus("Redis", DOWN, CONNECTION_FAILED);
        }
    }

    private ConnectionStatusResponse.ServiceStatus testElasticsearch() {
        try {
            restClient.performRequest(new Request("GET", "/_cluster/health"));
            return new ConnectionStatusResponse.ServiceStatus("Elasticsearch", UP, "Cluster health endpoint reachable");
        } catch (Exception exception) {
            log.warn("dependency_health_check_failed dependency=Elasticsearch", exception);
            return new ConnectionStatusResponse.ServiceStatus("Elasticsearch", DOWN, CONNECTION_FAILED);
        }
    }
}
