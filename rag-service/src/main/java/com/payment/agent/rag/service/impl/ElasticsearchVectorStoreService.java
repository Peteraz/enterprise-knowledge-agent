package com.payment.agent.rag.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.rag.config.RagProperties;
import com.payment.agent.rag.domain.model.RagSearchResult;
import com.payment.agent.rag.domain.model.VectorDocument;
import com.payment.agent.rag.service.EmbeddingService;
import com.payment.agent.rag.service.VectorStoreService;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.http.HttpEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.nio.entity.NStringEntity;
import org.apache.http.util.EntityUtils;
import org.elasticsearch.client.Request;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.ResponseException;
import org.elasticsearch.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：基于 Elasticsearch dense_vector 的知识分块向量存储实现。
 */
@Service
public class ElasticsearchVectorStoreService implements VectorStoreService {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchVectorStoreService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final RagProperties ragProperties;
    private final EmbeddingService embeddingService;

    public ElasticsearchVectorStoreService(
            RestClient restClient,
            ObjectMapper objectMapper,
            RagProperties ragProperties,
            EmbeddingService embeddingService
    ) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.ragProperties = ragProperties;
        this.embeddingService = embeddingService;
    }

    @PostConstruct
    public void init() {
        try {
            ensureIndex();
        } catch (RuntimeException exception) {
            log.warn("Elasticsearch index initialization skipped: {}", exception.getMessage());
        }
    }

    @Override
    public void ensureIndex() {
        String indexName = ragProperties.getIndexName();
        try {
            // 应用启动和检索写入前都会确认索引存在，降低本地首次启动的配置门槛。
            restClient.performRequest(new Request("HEAD", "/" + indexName));
        } catch (ResponseException exception) {
            if (exception.getResponse().getStatusLine().getStatusCode() == 404) {
                createIndex(indexName);
                return;
            }
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Check Elasticsearch index failed", exception);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Elasticsearch is unavailable", exception);
        }
    }

    @Override
    public void upsert(List<VectorDocument> documents) {
        ensureIndex();
        documents.forEach(this::upsertOne);
    }

    @Override
    public void deleteByDocumentId(Long documentId) {
        if (documentId == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "documentId is required");
        }
        ensureIndex();
        Map<String, Object> payload = Map.of(
                "query",
                Map.of("term", Map.of("document_id", String.valueOf(documentId)))
        );
        try {
            Request request = new Request("POST", "/" + ragProperties.getIndexName() + "/_delete_by_query");
            request.addParameter("refresh", "true");
            request.setEntity(jsonEntity(payload));
            restClient.performRequest(request);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Delete knowledge vectors failed", exception);
        }
    }

    @Override
    public List<RagSearchResult> search(String query, Long spaceId, int topK) {
        ensureIndex();
        float[] queryVector = embeddingService.embed(query);
        validateDimensions(queryVector);
        Map<String, Object> payload = buildSearchPayload(queryVector, spaceId, topK);
        try {
            Request request = new Request("POST", "/" + ragProperties.getIndexName() + "/_search");
            request.setEntity(jsonEntity(payload));
            Response response = restClient.performRequest(request);
            String body = EntityUtils.toString(response.getEntity());
            return parseSearchResults(body);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Vector search failed", exception);
        }
    }

    private void createIndex(String indexName) {
        // content_vector 用于语义召回，其他 metadata 字段用于空间隔离、展示引用和后续过滤。
        Map<String, Object> vectorMapping = Map.of(
                "type", "dense_vector",
                "dims", ragProperties.getEmbeddingDimensions(),
                "index", true,
                "similarity", "cosine"
        );
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("chunk_id", Map.of("type", "keyword"));
        properties.put("document_id", Map.of("type", "keyword"));
        properties.put("space_id", Map.of("type", "keyword"));
        properties.put("title", Map.of("type", "text", "fields", Map.of("keyword", Map.of("type", "keyword"))));
        properties.put("content", Map.of("type", "text", "analyzer", "standard"));
        properties.put("content_vector", vectorMapping);
        properties.put("doc_type", Map.of("type", "keyword"));
        properties.put("tags", Map.of("type", "keyword"));
        properties.put("enabled", Map.of("type", "boolean"));
        properties.put("created_at", Map.of("type", "date"));

        Map<String, Object> mapping = Map.of("mappings", Map.of("properties", properties));
        try {
            Request request = new Request("PUT", "/" + indexName);
            request.setEntity(jsonEntity(mapping));
            restClient.performRequest(request);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Create Elasticsearch index failed", exception);
        }
    }

    private void upsertOne(VectorDocument document) {
        validateDimensions(document.getVector());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("chunk_id", String.valueOf(document.getChunkId()));
        payload.put("document_id", String.valueOf(document.getDocumentId()));
        payload.put("space_id", String.valueOf(document.getSpaceId()));
        payload.put("title", document.getTitle());
        payload.put("content", document.getContent());
        payload.put("content_vector", toFloatList(document.getVector()));
        payload.put("doc_type", document.getDocType());
        payload.put("tags", document.getTags());
        payload.put("enabled", true);
        payload.put("created_at", Instant.now().toString());

        try {
            Request request = new Request(
                    "PUT",
                    "/" + ragProperties.getIndexName() + "/_doc/" + document.getChunkId()
            );
            request.setEntity(jsonEntity(payload));
            restClient.performRequest(request);
        } catch (IOException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Index knowledge chunk failed", exception);
        }
    }

    private Map<String, Object> buildSearchPayload(float[] queryVector, Long spaceId, int topK) {
        List<Map<String, Object>> filters = new ArrayList<>();
        filters.add(Map.of("term", Map.of("enabled", true)));
        if (spaceId != null) {
            filters.add(Map.of("term", Map.of("space_id", String.valueOf(spaceId))));
        }

        Map<String, Object> boolQuery = Map.of("bool", Map.of("filter", filters));
        // cosineSimilarity 原始范围约为 [-1, 1]，加 1 后让分数更适合做正向阈值过滤。
        Map<String, Object> script = Map.of(
                "source", "cosineSimilarity(params.query_vector, 'content_vector') + 1.0",
                "params", Map.of("query_vector", toFloatList(queryVector))
        );
        Map<String, Object> scriptScore = Map.of(
                "query", boolQuery,
                "script", script
        );
        return Map.of(
                "size", topK,
                "_source", List.of("chunk_id", "document_id", "space_id", "title", "content", "doc_type"),
                "query", Map.of("script_score", scriptScore)
        );
    }

    private List<RagSearchResult> parseSearchResults(String responseBody) throws IOException {
        JsonNode hits = objectMapper.readTree(responseBody).path("hits").path("hits");
        List<RagSearchResult> results = new ArrayList<>();
        for (JsonNode hit : hits) {
            JsonNode source = hit.path("_source");
            results.add(new RagSearchResult(
                    source.path("chunk_id").asLong(),
                    source.path("document_id").asLong(),
                    source.path("space_id").asLong(),
                    source.path("title").asText(),
                    source.path("content").asText(),
                    source.path("doc_type").asText(),
                    hit.path("_score").asDouble()
            ));
        }
        return results;
    }

    private HttpEntity jsonEntity(Object payload) throws IOException {
        return new NStringEntity(objectMapper.writeValueAsString(payload), ContentType.APPLICATION_JSON);
    }

    private List<Float> toFloatList(float[] vector) {
        List<Float> values = new ArrayList<>(vector.length);
        for (float value : vector) {
            values.add(value);
        }
        return values;
    }

    private void validateDimensions(float[] vector) {
        // 向量维度必须与 ES 索引 mapping 一致，否则写入或检索会在运行时失败。
        if (vector.length != ragProperties.getEmbeddingDimensions()) {
            throw new BusinessException(
                    ErrorCode.BAD_REQUEST,
                    "Embedding dimensions mismatch, expected " + ragProperties.getEmbeddingDimensions()
                            + " but was " + vector.length
            );
        }
    }
}
