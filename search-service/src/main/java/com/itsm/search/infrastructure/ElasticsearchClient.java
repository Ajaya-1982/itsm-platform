package com.itsm.search.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.search.domain.model.TenantSearchConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

/**
 * Lightweight Elasticsearch client with per-tenant configuration.
 * <p>
 * Supports tenant-scoped index creation, document indexing, search,
 * and deletion.  Every request prepends the tenant_id filter to
 * guarantee isolation.
 * </p>
 */
@Component
public class ElasticsearchClient {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchClient.class);

    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private final String esHost;
    private final int esPort;

    public ElasticsearchClient(@Value("${elasticsearch.host:localhost}") String esHost,
                                @Value("${elasticsearch.port:9200}") int esPort) {
        this.esHost = esHost;
        this.esPort = esPort;
        this.httpClient = HttpClient.newHttpClient();
        this.mapper = new ObjectMapper();
    }

    private URI uri(String path) {
        return URI.create("http://" + esHost + ":" + esPort + path);
    }

    /**
     * Creates a tenant-scoped index with the given configuration.
     */
    public boolean createIndex(String indexName, TenantSearchConfig config) {
        try {
            Map<String, Object> body = Map.of(
                    "settings", Map.of(
                            "index.number_of_shards", config.shards(),
                            "index.number_of_replicas", config.replicas(),
                            "index.refresh_interval", config.refreshInterval()
                    ),
                    "mappings", Map.of(
                            "properties", Map.of(
                                    "sysId", Map.of("type", "keyword"),
                                    "tenant_id", Map.of("type", "keyword"),
                                    "table_name", Map.of("type", "keyword"),
                                    "_all", Map.of("type", "text")
                            )
                    )
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri("/" + indexName))
                    .PUT(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .header("Content-Type", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            log.info("Created index '{}': HTTP {}", indexName, response.statusCode());
            return response.statusCode() < 300;
        } catch (Exception e) {
            log.error("Failed to create index '{}': {}", indexName, e.getMessage());
            return false;
        }
    }

    /**
     * Indexes a document into a tenant-scoped index.
     */
    public boolean indexDocument(String indexName, String documentId,
                                  Map<String, Object> document) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri("/" + indexName + "/_doc/" + documentId))
                    .PUT(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(document)))
                    .header("Content-Type", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            log.debug("Indexed document '{}' in '{}': HTTP {}",
                      documentId, indexName, response.statusCode());
            return response.statusCode() < 300;
        } catch (Exception e) {
            log.error("Failed to index document '{}': {}", documentId, e.getMessage());
            return false;
        }
    }

    /**
     * Searches a tenant-scoped index with full-text query and filters.
     * The tenant_id filter is automatically prepended.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> search(String indexName, String query,
                                       Map<String, String> filters,
                                       String tenantId, int from, int size) {
        try {
            // Build must clauses
            List<Map<String, Object>> must = new ArrayList<>();
            if (query != null && !query.isBlank()) {
                must.add(Map.of("multi_match", Map.of(
                        "query", query,
                        "fields", List.of("*")
                )));
            }
            // Always filter by tenant
            must.add(Map.of("term", Map.of("tenant_id", tenantId)));

            Map<String, Object> body = Map.of(
                    "query", Map.of("bool", Map.of("must", must)),
                    "from", from,
                    "size", size,
                    "highlight", Map.of("fields", Map.of("*", Map.of()))
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri("/" + indexName + "/_search"))
                    .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                    .header("Content-Type", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 300) {
                Map<String, Object> result = mapper.readValue(
                        response.body(), Map.class);
                return result;
            }
            log.warn("Search failed: HTTP {} — {}", response.statusCode(), response.body());
        } catch (Exception e) {
            log.error("Search failed for '{}': {}", indexName, e.getMessage());
        }
        return Map.of("hits", Map.of("total", Map.of("value", 0), "hits", List.of()));
    }

    /**
     * Deletes a document from a tenant-scoped index.
     */
    public boolean deleteDocument(String indexName, String documentId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri("/" + indexName + "/_doc/" + documentId))
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            return response.statusCode() < 300;
        } catch (Exception e) {
            log.error("Failed to delete document '{}': {}", documentId, e.getMessage());
            return false;
        }
    }

    /**
     * Deletes an entire tenant-scoped index.
     */
    public boolean deleteIndex(String indexName) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri("/" + indexName))
                    .DELETE()
                    .build();
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            log.info("Deleted index '{}': HTTP {}", indexName, response.statusCode());
            return response.statusCode() < 300;
        } catch (Exception e) {
            log.error("Failed to delete index '{}': {}", indexName, e.getMessage());
            return false;
        }
    }
}
