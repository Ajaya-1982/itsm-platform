package com.itsm.ai.domain.service;

import com.itsm.ai.domain.model.*;
import com.itsm.ai.infrastructure.AiProviderHealthCheck;
import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class AiRouter {

    private static final Logger log = LoggerFactory.getLogger(AiRouter.class);
    private final Map<String, AtomicInteger> roundRobinCounters = new ConcurrentHashMap<>();
    private final AiProviderHealthCheck healthCheck;

    public enum Strategy { CHEAPEST_FIRST, BEST_QUALITY, ROUND_ROBIN, LEAST_LATENCY }

    public AiRouter(AiProviderHealthCheck healthCheck) {
        this.healthCheck = healthCheck;
    }

    public String selectProvider(TenantAiConfig config, Strategy strategy,
                                  List<AiProvider> providers) {
        String tenantId = TenantContext.getRequired();

        // Filter by data residency
        List<AiProvider> eligible = providers.stream()
                .filter(p -> config.canUseProvider(p.getType()))
                .filter(AiProvider::isActive)
                .filter(p -> healthCheck.isHealthy(p.getProviderId()))
                .sorted(Comparator.comparingInt(AiProvider::getPriority))
                .toList();

        if (eligible.isEmpty()) {
            throw new RuntimeException("No eligible AI providers for tenant '" + tenantId + "'");
        }

        return switch (strategy) {
            case CHEAPEST_FIRST -> selectCheapest(eligible);
            case BEST_QUALITY -> selectBestQuality(eligible);
            case ROUND_ROBIN -> selectRoundRobin(eligible);
            case LEAST_LATENCY -> selectLeastLatency(eligible);
        };
    }

    private String selectCheapest(List<AiProvider> providers) {
        // Priority-based: DEEPSEEK → QWEN → GEMMA → ANTHROPIC → OPENAI
        return providers.getFirst().getProviderId();
    }

    private String selectBestQuality(List<AiProvider> providers) {
        return providers.getLast().getProviderId();
    }

    private String selectRoundRobin(List<AiProvider> providers) {
        String tenantId = TenantContext.getRequired();
        int idx = roundRobinCounters
                .computeIfAbsent(tenantId, k -> new AtomicInteger(0))
                .getAndIncrement() % providers.size();
        return providers.get(idx).getProviderId();
    }

    private String selectLeastLatency(List<AiProvider> providers) {
        return providers.stream()
                .min(Comparator.comparingLong(p ->
                        healthCheck.getAvgLatency(p.getProviderId())))
                .orElse(providers.getFirst())
                .getProviderId();
    }
}
