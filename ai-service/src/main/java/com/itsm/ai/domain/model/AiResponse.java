package com.itsm.ai.domain.model;

public record AiResponse(
        String content,
        int tokensUsed,
        String provider,
        long latencyMs,
        String model,
        String finishReason
) {}
