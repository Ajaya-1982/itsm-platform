package com.itsm.search.domain.model;

import java.util.Map;
import java.util.Objects;

/**
 * Represents an Elasticsearch index configuration for a tenant table.
 */
public final class SearchIndex {

    private final String tableName;
    private final String tenantId;
    private final Map<String, Object> mapping;
    private final Map<String, Object> settings;

    public SearchIndex(String tableName, String tenantId,
                        Map<String, Object> mapping, Map<String, Object> settings) {
        this.tableName = Objects.requireNonNull(tableName);
        this.tenantId = Objects.requireNonNull(tenantId);
        this.mapping = mapping != null ? Map.copyOf(mapping) : Map.of();
        this.settings = settings != null ? Map.copyOf(settings) : Map.of();
    }

    /** Returns the tenant-scoped index name: {tenantId}_{tableName} */
    public String indexName() {
        return tenantId + "_" + tableName;
    }

    public String tableName() { return tableName; }
    public String tenantId() { return tenantId; }
    public Map<String, Object> mapping() { return mapping; }
    public Map<String, Object> settings() { return settings; }
}
