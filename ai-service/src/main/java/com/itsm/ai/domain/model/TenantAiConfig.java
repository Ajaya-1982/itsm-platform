package com.itsm.ai.domain.model;

import com.itsm.common.model.ValueObject;
import java.util.Objects;
import java.util.Set;

public final class TenantAiConfig implements ValueObject {

    private final String tenantId;
    private final String defaultProvider;
    private final Set<String> allowedModels;
    private final int maxTokensPerRequest;
    private final int rateLimitPerMinute;
    private final String dataResidency;  // EU, US, ANY

    public TenantAiConfig(String tenantId) {
        this(tenantId, "DEEPSEEK", Set.of("deepseek-chat","qwen-72b","gemma-27b"),
                4096, 30, "ANY");
    }

    public TenantAiConfig(String tenantId, String defaultProvider,
                           Set<String> allowedModels, int maxTokensPerRequest,
                           int rateLimitPerMinute, String dataResidency) {
        this.tenantId = Objects.requireNonNull(tenantId);
        this.defaultProvider = Objects.requireNonNull(defaultProvider);
        this.allowedModels = Set.copyOf(allowedModels);
        this.maxTokensPerRequest = maxTokensPerRequest;
        this.rateLimitPerMinute = rateLimitPerMinute;
        this.dataResidency = Objects.requireNonNull(dataResidency);
    }

    public String tenantId() { return tenantId; }
    public String defaultProvider() { return defaultProvider; }
    public Set<String> allowedModels() { return allowedModels; }
    public int maxTokensPerRequest() { return maxTokensPerRequest; }
    public int rateLimitPerMinute() { return rateLimitPerMinute; }
    public String dataResidency() { return dataResidency; }

    public boolean canUseProvider(String provider) {
        return dataResidency.equals("ANY") || provider.startsWith(dataResidency);
    }
}
