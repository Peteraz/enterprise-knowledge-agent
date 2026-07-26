package com.payment.agent.rag.config;

import java.net.URI;
import java.util.Arrays;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Elasticsearch low-level REST client configuration for vector operations.
 */
@Configuration
@EnableConfigurationProperties(RagProperties.class)
public class ElasticsearchClientConfig {

    @Bean(destroyMethod = "close")
    public RestClient elasticsearchRestClient(@Value("${spring.elasticsearch.uris:http://localhost:9200}") String uris) {
        HttpHost[] hosts = Arrays.stream(uris.split(","))
                .map(String::trim)
                .filter(uri -> !uri.isBlank())
                .map(this::toHttpHost)
                .toArray(HttpHost[]::new);
        return RestClient.builder(hosts).build();
    }

    private HttpHost toHttpHost(String uri) {
        URI parsed = URI.create(uri);
        return new HttpHost(parsed.getHost(), parsed.getPort(), parsed.getScheme());
    }
}
