package com.itsm.scheduler.infrastructure;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;

@Component
public class ScheduleMetrics {

    private final MeterRegistry registry;
    private final Map<String, AtomicLong> jobCounters = new ConcurrentHashMap<>();

    public ScheduleMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    public void recordJobSuccess(String tenantId, String jobName) {
        registry.counter("scheduler.jobs.success", Tags.of("tenant", tenantId, "job", jobName))
                .increment();
    }

    public void recordJobFailure(String tenantId, String jobName) {
        registry.counter("scheduler.jobs.failure", Tags.of("tenant", tenantId, "job", jobName))
                .increment();
    }

    public void recordJobLatency(String tenantId, String jobName, long durationMs) {
        registry.timer("scheduler.jobs.latency", Tags.of("tenant", tenantId, "job", jobName))
                .record(java.time.Duration.ofMillis(durationMs));
    }

    public void recordQueueDepth(String tenantId, int depth) {
        registry.gauge("scheduler.queue.depth", Tags.of("tenant", tenantId), depth);
    }
}
