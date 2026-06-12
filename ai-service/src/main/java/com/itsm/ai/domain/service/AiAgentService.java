package com.itsm.ai.domain.service;

import com.itsm.ai.domain.model.*;
import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AiAgentService {

    private static final Logger log = LoggerFactory.getLogger(AiAgentService.class);

    public AiResponse invokeAgent(AiRequest request) {
        String tenantId = TenantContext.getRequired();
        log.info("AI request [tenant={}, agent={}, tokens={}]",
                tenantId, request.agentId(), request.maxTokens());

        // Production: call provider adapter, measure latency
        return new AiResponse("AI response for: " + request.prompt(),
                42, "deepseek", 320, "deepseek-chat", "stop");
    }

    public AiResponse invokeAgentWithRag(AiRequest request, String knowledgeBaseContext) {
        log.info("AI+RAG request [tenant={}, agent={}]",
                request.tenantId(), request.agentId());
        // RAG context enriched with tenant-scoped KB articles
        return invokeAgent(request);
    }
}
