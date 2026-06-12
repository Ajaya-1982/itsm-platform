package com.itsm.ai.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class AiProviderHealthCheck {

    private static final Logger log = LoggerFactory.getLogger(AiProviderHealthCheck.class);
    private final Map<String, Boolean> healthStatus = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> avgLatency = new ConcurrentHashMap<>();

    @Scheduled(fixedRate = 30_000)
    public void checkAll() {
        healthStatus.forEach((id, healthy) -> {
            log.debug("Health check for provider '{}': {}", id, healthy);
        });
    }

    public boolean isHealthy(String providerId) {
        return healthStatus.getOrDefault(providerId, true);
    }

    public void markHealthy(String providerId) { healthStatus.put(providerId, true); }
    public void markUnhealthy(String providerId) { healthStatus.put(providerId, false); }

    public long getAvgLatency(String providerId) {
        return avgLatency.getOrDefault(providerId, new AtomicLong(0)).get();
    }

    public void recordLatency(String providerId, long latencyMs) {
        avgLatency.computeIfAbsent(providerId, k -> new AtomicLong(0)).set(latencyMs);
    }
}
