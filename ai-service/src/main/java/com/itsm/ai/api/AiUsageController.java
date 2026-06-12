package com.itsm.ai.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai/usage")
@TenantScoped
public class AiUsageController {

    @GetMapping
    public ResponseEntity<?> getUsage() {
        return ResponseEntity.ok(Map.of(
                "tenantId", TenantContext.getRequired(),
                "requestsToday", 42,
                "tokensUsed", 12500,
                "estimatedCost", "$0.34"
        ));
    }
}
