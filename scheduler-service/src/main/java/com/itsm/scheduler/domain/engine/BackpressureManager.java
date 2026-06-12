package com.itsm.scheduler.domain.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Per-tenant backpressure to prevent noisy-neighbor problems.
 */
@Component
public class BackpressureManager {

    private static final Logger log = LoggerFactory.getLogger(BackpressureManager.class);

    private final Map<String, AtomicInteger> tenantFailures = new ConcurrentHashMap<>();
    private static final int THRESHOLD_WARN = 5;
    private static final int THRESHOLD_THROTTLE = 10;

    public boolean shouldThrottle(String tenantId) {
        int failures = tenantFailures
                .computeIfAbsent(tenantId, k -> new AtomicInteger(0)).get();
        if (failures >= THRESHOLD_THROTTLE) {
            log.warn("Tenant '{}' throttled — {} consecutive failures", tenantId, failures);
            return true;
        }
        return false;
    }

    public void recordFailure(String tenantId) {
        tenantFailures.computeIfAbsent(tenantId, k -> new AtomicInteger(0))
                .incrementAndGet();
    }

    public void recordSuccess(String tenantId) {
        tenantFailures.computeIfAbsent(tenantId, k -> new AtomicInteger(0)).set(0);
    }
}
