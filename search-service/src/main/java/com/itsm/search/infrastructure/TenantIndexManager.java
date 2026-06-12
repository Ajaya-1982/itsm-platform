package com.itsm.search.infrastructure;

import com.itsm.search.domain.model.SearchIndex;
import com.itsm.search.domain.model.TenantSearchConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TenantIndexManager {

    private static final Logger log = LoggerFactory.getLogger(TenantIndexManager.class);
    private final Map<String, SearchIndex> indices = new ConcurrentHashMap<>();

    public void createTenantIndex(String tableName, String tenantId,
                                   TenantSearchConfig config) {
        String indexName = tenantId + "_" + tableName;
        Map<String, Object> settings = Map.of(
                "index.number_of_shards", config.shards(),
                "index.number_of_replicas", config.replicas(),
                "index.refresh_interval", config.refreshInterval()
        );
        SearchIndex index = new SearchIndex(tableName, tenantId, Map.of(), settings);
        indices.put(indexName, index);
        log.info("Created search index '{}' for tenant '{}' ({} shards, {} replicas)",
                 indexName, tenantId, config.shards(), config.replicas());
        // Production: Elasticsearch indices.create()
    }

    public void deleteTenantIndex(String tableName, String tenantId) {
        String indexName = tenantId + "_" + tableName;
        indices.remove(indexName);
        log.info("Deleted search index '{}'", indexName);
    }

    public boolean indexExists(String tableName, String tenantId) {
        return indices.containsKey(tenantId + "_" + tableName);
    }
}
