package com.itsm.ai.infrastructure;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.itsm.common.tenant.TenantContext;
import com.itsm.common.util.TenantUtils;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Component
public class AiCache {

    private final Cache<String, String> semanticCache;

    public AiCache() {
        this.semanticCache = Caffeine.newBuilder()
                .maximumSize(100_000)
                .expireAfterWrite(Duration.ofHours(1))
                .recordStats()
                .build();
    }

    public Optional<String> get(String prompt, String model) {
        String key = TenantUtils.tenantScopedKey("ai", hash(prompt) + ":" + model);
        return Optional.ofNullable(semanticCache.getIfPresent(key));
    }

    public void put(String prompt, String model, String response) {
        String key = TenantUtils.tenantScopedKey("ai", hash(prompt) + ":" + model);
        semanticCache.put(key, response);
    }

    public void invalidateTenant(String tenantId) {
        semanticCache.asMap().keySet().removeIf(k -> k.startsWith(tenantId + ":"));
    }

    private String hash(String input) {
        return Integer.toHexString(input.hashCode());
    }
}
