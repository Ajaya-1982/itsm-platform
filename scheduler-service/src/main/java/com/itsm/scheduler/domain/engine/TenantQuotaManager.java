package com.itsm.scheduler.domain.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Enforces per-tenant job execution quotas.
 */
@Component
public class TenantQuotaManager {

    private static final Logger log = LoggerFactory.getLogger(TenantQuotaManager.class);
    private final Map<String, AtomicInteger> runningJobs = new ConcurrentHashMap<>();
    private final Map<String, Integer> quotaLimits = new ConcurrentHashMap<>();

    private static final int DEFAULT_QUOTA = 10;

    public boolean tryAcquire(String tenantId) {
        int limit = quotaLimits.getOrDefault(tenantId, DEFAULT_QUOTA);
        AtomicInteger count = runningJobs.computeIfAbsent(tenantId, k -> new AtomicInteger(0));
        if (count.incrementAndGet() > limit) {
            count.decrementAndGet();
            log.warn("Tenant '{}' exceeded quota: {}/{}", tenantId, count.get(), limit);
            return false;
        }
        return true;
    }

    public void release(String tenantId) {
        AtomicInteger count = runningJobs.get(tenantId);
        if (count != null) count.decrementAndGet();
    }

    public void setQuota(String tenantId, int limit) {
        quotaLimits.put(tenantId, limit);
    }

    public int getRunningCount(String tenantId) {
        return runningJobs.getOrDefault(tenantId, new AtomicInteger(0)).get();
    }
}
