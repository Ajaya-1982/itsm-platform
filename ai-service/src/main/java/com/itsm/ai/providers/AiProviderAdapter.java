package com.itsm.ai.providers;

import com.itsm.ai.domain.model.AiResponse;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Common interface for all AI provider adapters. */
public interface AiProviderAdapter {

    String getProviderType();
    AiResponse complete(String model, String prompt, Map<String, Object> params);
    CompletableFuture<AiResponse> completeAsync(String model, String prompt,
                                                  Map<String, Object> params);
    boolean isHealthy();
    long getAvgLatencyMs();
    int getTokenCount(String text);
}
