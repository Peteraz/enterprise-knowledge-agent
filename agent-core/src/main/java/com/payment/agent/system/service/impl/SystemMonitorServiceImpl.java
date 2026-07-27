package com.payment.agent.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.payment.agent.knowledge.domain.entity.KbDocument;
import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import com.payment.agent.knowledge.domain.entity.KbSpace;
import com.payment.agent.knowledge.mapper.KbDocumentChunkMapper;
import com.payment.agent.knowledge.mapper.KbDocumentMapper;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.memory.entity.MessageEntity;
import com.payment.agent.memory.mapper.MessageMapper;
import com.payment.agent.rag.config.RagProperties;
import com.payment.agent.system.api.response.ConnectionStatusResponse;
import com.payment.agent.system.api.response.DashboardMetricsResponse;
import com.payment.agent.system.api.response.RuntimeSettingsResponse;
import com.payment.agent.system.service.SystemMonitorService;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Default read-only system monitoring implementation.
 */
@Service
public class SystemMonitorServiceImpl implements SystemMonitorService {

    private static final String UP = "UP";
    private static final String DOWN = "DOWN";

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
        Long knowledgeBaseCount = scoped ? 1L : kbSpaceMapper.selectCount(new LambdaQueryWrapper<KbSpace>().eq(KbSpace::getStatus, 1));
        Long documentCount = kbDocumentMapper.selectCount(new LambdaQueryWrapper<KbDocument>()
                .eq(scoped, KbDocument::getSpaceId, spaceId));
        Long chunkCount = kbDocumentChunkMapper.selectCount(new LambdaQueryWrapper<KbDocumentChunk>()
                .eq(scoped, KbDocumentChunk::getSpaceId, spaceId));
        Long messageCount = messageMapper.selectCount(new LambdaQueryWrapper<MessageEntity>());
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
                status.redis().status(),
                status.elasticsearch().status(),
                status.mysql().status()
        );
    }

    @Override
    public ConnectionStatusResponse testConnections() {
        return new ConnectionStatusResponse(testMysql(), testRedis(), testElasticsearch());
    }

    private Long sumTokenUsage() {
        return messageMapper.selectList(new LambdaQueryWrapper<MessageEntity>()).stream()
                .map(MessageEntity::getTokenCount)
                .filter(value -> value != null && value > 0)
                .mapToLong(Integer::longValue)
                .sum();
    }

    private Long countMessagesSince(LocalDateTime startTime) {
        return messageMapper.selectCount(new LambdaQueryWrapper<MessageEntity>()
                .ge(MessageEntity::getCreatedTime, startTime));
    }

    private List<DashboardMetricsResponse.TrendPoint> buildSevenDayTrend() {
        List<DashboardMetricsResponse.TrendPoint> points = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int index = 6; index >= 0; index--) {
            LocalDate date = today.minusDays(index);
            Long count = messageMapper.selectCount(new LambdaQueryWrapper<MessageEntity>()
                    .ge(MessageEntity::getCreatedTime, date.atStartOfDay())
                    .lt(MessageEntity::getCreatedTime, date.plusDays(1).atStartOfDay()));
            points.add(new DashboardMetricsResponse.TrendPoint(date.toString(), count));
        }
        return points;
    }

    private ConnectionStatusResponse.ServiceStatus testMysql() {
        try (Connection connection = dataSource.getConnection()) {
            return new ConnectionStatusResponse.ServiceStatus("MySQL", UP, connection.getMetaData().getURL());
        } catch (Exception exception) {
            return new ConnectionStatusResponse.ServiceStatus("MySQL", DOWN, exception.getMessage());
        }
    }

    private ConnectionStatusResponse.ServiceStatus testRedis() {
        try {
            String pong = redisTemplate.getConnectionFactory().getConnection().ping();
            return new ConnectionStatusResponse.ServiceStatus("Redis", UP, pong);
        } catch (Exception exception) {
            return new ConnectionStatusResponse.ServiceStatus("Redis", DOWN, exception.getMessage());
        }
    }

    private ConnectionStatusResponse.ServiceStatus testElasticsearch() {
        try {
            restClient.performRequest(new Request("GET", "/_cluster/health"));
            return new ConnectionStatusResponse.ServiceStatus("Elasticsearch", UP, "Cluster health endpoint reachable");
        } catch (Exception exception) {
            return new ConnectionStatusResponse.ServiceStatus("Elasticsearch", DOWN, exception.getMessage());
        }
    }
}
