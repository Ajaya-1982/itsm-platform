package com.itsm.ai.domain.model;

import java.util.Map;

public record AiRequest(
        String tenantId,
        String agentId,
        String prompt,
        Map<String, Object> context,
        int maxTokens
) {
    public AiRequest {
        if (maxTokens < 1) maxTokens = 2048;
    }
}
