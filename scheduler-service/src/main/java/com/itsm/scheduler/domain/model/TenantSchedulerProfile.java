package com.itsm.scheduler.domain.model;

import com.itsm.common.model.ValueObject;
import java.util.Objects;
import java.util.Set;

/**
 * Per-tenant scheduler resource limits and quotas.
 */
public final class TenantSchedulerProfile implements ValueObject {

    private final String tenantId;
    private final int maxConcurrentJobs;
    private final Set<String> allowedExecutionModes;
    private final int dedicatedPoolSize;
    private final int quotaLimitPerHour;

    public TenantSchedulerProfile(String tenantId) {
        this(tenantId, 10, Set.of("SYNC","ASYNC","BATCH","FANOUT","PIPELINE"), 4, 1000);
    }

    public TenantSchedulerProfile(String tenantId, int maxConcurrentJobs,
                                   Set<String> allowedExecutionModes,
                                   int dedicatedPoolSize, int quotaLimitPerHour) {
        this.tenantId = Objects.requireNonNull(tenantId);
        this.maxConcurrentJobs = maxConcurrentJobs;
        this.allowedExecutionModes = Set.copyOf(allowedExecutionModes);
        this.dedicatedPoolSize = dedicatedPoolSize;
        this.quotaLimitPerHour = quotaLimitPerHour;
    }

    public String tenantId() { return tenantId; }
    public int maxConcurrentJobs() { return maxConcurrentJobs; }
    public Set<String> allowedExecutionModes() { return allowedExecutionModes; }
    public int dedicatedPoolSize() { return dedicatedPoolSize; }
    public int quotaLimitPerHour() { return quotaLimitPerHour; }
}
