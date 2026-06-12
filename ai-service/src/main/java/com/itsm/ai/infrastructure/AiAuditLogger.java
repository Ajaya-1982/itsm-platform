package com.itsm.ai.infrastructure;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AiAuditLogger {

    private static final Logger log = LoggerFactory.getLogger("AI_AUDIT");

    public void logInteraction(String agentId, String prompt, String response,
                                String provider, int tokens, String tenantId) {
        log.info("AI_INTERACTION tenant={} agent={} provider={} tokens={} prompt={} response={}",
                tenantId != null ? tenantId : TenantContext.get(),
                agentId, provider, tokens,
                truncate(prompt, 200), truncate(response, 200));
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "null";
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }
}
