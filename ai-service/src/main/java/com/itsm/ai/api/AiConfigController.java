package com.itsm.ai.api;

import com.itsm.ai.domain.model.TenantAiConfig;
import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai/config")
@TenantScoped
public class AiConfigController {

    @GetMapping
    public ResponseEntity<?> getConfig() {
        String tenantId = TenantContext.getRequired();
        TenantAiConfig config = new TenantAiConfig(tenantId);
        return ResponseEntity.ok(config);
    }

    @PutMapping
    public ResponseEntity<?> updateConfig(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok(Map.of("status", "UPDATED"));
    }
}
