package com.itsm.search.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.search.domain.model.SearchQuery;
import com.itsm.search.domain.model.SearchResult;
import com.itsm.search.infrastructure.ElasticsearchClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);
    private final ElasticsearchClient esClient;

    public SearchService(ElasticsearchClient esClient) { this.esClient = esClient; }

    @SuppressWarnings("unchecked")
    public SearchResult search(SearchQuery query) {
        String tenantId = TenantContext.getRequired();
        String indexName = tenantId + "_" + (query.tableName() != null ? query.tableName() : "*");
        long start = System.currentTimeMillis();

        try {
            Map<String, Object> esResult = esClient.search(indexName, query.query(),
                    query.filters(), tenantId,
                    query.page() * query.size(), query.size());

            Map<String, Object> hits = (Map<String, Object>) esResult.get("hits");
            if (hits == null) return SearchResult.empty(query.page(), query.size());

            Map<String, Object> totalObj = (Map<String, Object>) hits.get("total");
            long totalHits = totalObj != null
                    ? ((Number) totalObj.getOrDefault("value", 0)).longValue() : 0;

            List<Map<String, Object>> hitsList = (List<Map<String, Object>>) hits.get("hits");
            List<Map<String, Object>> records = new ArrayList<>();
            Map<String, Map<String, Long>> facets = new LinkedHashMap<>();
            Map<String, List<String>> highlights = new LinkedHashMap<>();

            if (hitsList != null) {
                for (Map<String, Object> hit : hitsList) {
                    Map<String, Object> source = (Map<String, Object>) hit.get("_source");
                    if (source != null) records.add(source);

                    Map<String, Object> hl = (Map<String, Object>) hit.get("highlight");
                    if (hl != null) {
                        String id = (String) hit.get("_id");
                        List<String> frags = new ArrayList<>();
                        hl.values().forEach(v -> {
                            if (v instanceof List) frags.addAll((List<String>) v);
                            else frags.add(String.valueOf(v));
                        });
                        highlights.put(id, frags);
                    }
                }
            }

            long took = System.currentTimeMillis() - start;
            log.debug("Search [{}] '{}': {} hits in {}ms", indexName, query.query(), totalHits, took);
            return new SearchResult(records, facets, totalHits, highlights,
                    query.page(), query.size(), took);

        } catch (Exception e) {
            log.warn("Search failed for '{}': {} — returning empty", indexName, e.getMessage());
            return SearchResult.empty(query.page(), query.size());
        }
    }

    public void indexRecord(String tableName, String recordId, Map<String, Object> fields) {
        String tenantId = TenantContext.getRequired();
        String indexName = tenantId + "_" + tableName;
        fields.put("tenant_id", tenantId);
        try {
            esClient.indexDocument(indexName, recordId, fields);
        } catch (Exception e) {
            log.warn("Failed to index record {}.{}: {}", tableName, recordId, e.getMessage());
        }
    }

    public void deleteRecord(String tableName, String recordId) {
        String tenantId = TenantContext.getRequired();
        try {
            esClient.deleteDocument(tenantId + "_" + tableName, recordId);
        } catch (Exception e) {
            log.warn("Failed to delete from index {}.{}: {}", tableName, recordId, e.getMessage());
        }
    }

    public void rebuildIndex(String tableName) {
        String tenantId = TenantContext.getRequired();
        log.info("Rebuilding search index for {}_{}", tenantId, tableName);
        // Phase 1: drop old index, Phase 2: bulk reindex from record-service
        try {
            esClient.deleteIndex(tenantId + "_" + tableName);
        } catch (Exception ignored) {}
    }
}
