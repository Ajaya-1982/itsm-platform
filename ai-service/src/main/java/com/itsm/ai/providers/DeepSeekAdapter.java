package com.itsm.ai.providers;

import com.itsm.ai.domain.model.AiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Component
public class DeepSeekAdapter implements AiProviderAdapter {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekAdapter.class);

    @Override public String getProviderType() { return "DEEPSEEK"; }

    @Override
    public AiResponse complete(String model, String prompt, Map<String, Object> params) {
        log.debug("DeepSeek completion: model={}, prompt length={}", model, prompt.length());
        // Production: HTTP call to DeepSeek API
        return new AiResponse("DeepSeek response", getTokenCount(prompt),
                "DEEPSEEK", 250, model, "stop");
    }

    @Override
    public CompletableFuture<AiResponse> completeAsync(String model, String prompt,
                                                        Map<String, Object> params) {
        return CompletableFuture.supplyAsync(() -> complete(model, prompt, params));
    }

    @Override public boolean isHealthy() { return true; }
    @Override public long getAvgLatencyMs() { return 250; }
    @Override public int getTokenCount(String text) {
        return text == null ? 0 : text.length() / 4;
    }
}
