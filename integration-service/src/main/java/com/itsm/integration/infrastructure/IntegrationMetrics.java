package com.itsm.integration.infrastructure;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.springframework.stereotype.Component;

@Component
public class IntegrationMetrics {

    private final MeterRegistry registry;

    public IntegrationMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void recordExecution(String tenantId, String integrationName,
                                 String status, long durationMs) {
        registry.counter("integration.executions",
                Tags.of("tenant", tenantId, "integration", integrationName, "status", status))
                .increment();
        registry.timer("integration.latency",
                Tags.of("tenant", tenantId, "integration", integrationName))
                .record(java.time.Duration.ofMillis(durationMs));
    }
}
