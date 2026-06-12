package com.itsm.ai.providers;

import com.itsm.ai.domain.model.AiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class AnthropicAdapter implements AiProviderAdapter {

    private static final Logger log = LoggerFactory.getLogger(AnthropicAdapter.class);

    @Override public String getProviderType() { return "ANTHROPIC"; }

    @Override
    public AiResponse complete(String model, String prompt, Map<String, Object> params) {
        log.debug("Anthropic completion: model={}", model);
        return new AiResponse("Claude response", getTokenCount(prompt),
                "ANTHROPIC", 400, model, "stop");
    }

    @Override public CompletableFuture<AiResponse> completeAsync(String m, String p,
                                                                   Map<String, Object> params) {
        return CompletableFuture.supplyAsync(() -> complete(m, p, params));
    }

    @Override public boolean isHealthy() { return true; }
    @Override public long getAvgLatencyMs() { return 400; }
    @Override public int getTokenCount(String t) { return t == null ? 0 : t.length() / 4; }
}
