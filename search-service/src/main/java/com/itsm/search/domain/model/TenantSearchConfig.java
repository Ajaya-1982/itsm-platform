package com.itsm.search.domain.model;

import com.itsm.common.model.ValueObject;
import java.util.Objects;

public final class TenantSearchConfig implements ValueObject {

    private final String tenantId;
    private final String indexPrefix;
    private final String refreshInterval;
    private final int shards;
    private final int replicas;

    public TenantSearchConfig(String tenantId) {
        this(tenantId, "itsm_", "5s", 1, 0);
    }

    public TenantSearchConfig(String tenantId, String indexPrefix,
                               String refreshInterval, int shards, int replicas) {
        this.tenantId = Objects.requireNonNull(tenantId);
        this.indexPrefix = Objects.requireNonNull(indexPrefix);
        this.refreshInterval = Objects.requireNonNull(refreshInterval);
        this.shards = shards;
        this.replicas = replicas;
    }

    public String tenantId() { return tenantId; }
    public String indexPrefix() { return indexPrefix; }
    public String refreshInterval() { return refreshInterval; }
    public int shards() { return shards; }
    public int replicas() { return replicas; }
}
