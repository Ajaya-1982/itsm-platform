package com.itsm.ai.infrastructure;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.springframework.stereotype.Component;

@Component
public class AiUsageMetrics {

    private final MeterRegistry registry;

    public AiUsageMetrics(MeterRegistry registry) { this.registry = registry; }

    public void recordRequest(String tenantId, String provider, String model,
                               int tokens, long latencyMs) {
        registry.counter("ai.requests",
                Tags.of("tenant", tenantId, "provider", provider, "model", model)).increment();
        registry.counter("ai.tokens",
                Tags.of("tenant", tenantId, "provider", provider)).increment(tokens);
        registry.timer("ai.latency",
                Tags.of("tenant", tenantId, "provider", provider))
                .record(java.time.Duration.ofMillis(latencyMs));
    }
}
