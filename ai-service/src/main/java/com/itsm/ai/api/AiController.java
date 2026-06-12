package com.itsm.ai.api;

import com.itsm.ai.domain.model.*;
import com.itsm.ai.domain.service.AiAgentService;
import com.itsm.ai.domain.service.AiRouter;
import com.itsm.ai.infrastructure.AiAuditLogger;
import com.itsm.ai.infrastructure.AiUsageMetrics;
import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@TenantScoped
public class AiController {

    private final AiAgentService agentService;
    private final AiAuditLogger auditLogger;
    private final AiUsageMetrics metrics;

    public AiController(AiAgentService agentService, AiAuditLogger auditLogger,
                         AiUsageMetrics metrics) {
        this.agentService = agentService;
        this.auditLogger = auditLogger;
        this.metrics = metrics;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiResponse> chat(@RequestBody Map<String, Object> body) {
        String tenantId = TenantContext.getRequired();
        AiRequest request = new AiRequest(tenantId,
                (String) body.get("agentId"),
                (String) body.get("prompt"),
                (Map<String, Object>) body.get("context"),
                body.containsKey("maxTokens") ? (int) body.get("maxTokens") : 2048);

        AiResponse response = agentService.invokeAgent(request);
        auditLogger.logInteraction(request.agentId(), request.prompt(),
                response.content(), response.provider(), response.tokensUsed(), tenantId);
        metrics.recordRequest(tenantId, response.provider(), response.model(),
                response.tokensUsed(), response.latencyMs());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/chat/stream")
    public ResponseEntity<?> chatStream(@RequestBody Map<String, Object> body) {
        // Production: SSE streaming response
        return ResponseEntity.ok(Map.of("status", "streaming not implemented in stub"));
    }

    @PostMapping("/agents/{agentId}/invoke")
    public ResponseEntity<AiResponse> invokeAgent(@PathVariable String agentId,
                                                    @RequestBody Map<String, Object> body) {
        AiRequest request = new AiRequest(TenantContext.getRequired(), agentId,
                (String) body.get("prompt"),
                (Map<String, Object>) body.get("context"),
                body.containsKey("maxTokens") ? (int) body.get("maxTokens") : 2048);
        return ResponseEntity.ok(agentService.invokeAgent(request));
    }
}
