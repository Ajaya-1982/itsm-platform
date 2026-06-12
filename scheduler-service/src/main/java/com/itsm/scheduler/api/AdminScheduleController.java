package com.itsm.scheduler.api;

import com.itsm.common.annotation.CrossTenant;
import com.itsm.scheduler.domain.engine.ScheduleEngine;
import com.itsm.scheduler.domain.engine.TenantQuotaManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/schedules")
@CrossTenant
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class AdminScheduleController {

    private final ScheduleEngine engine;
    private final TenantQuotaManager quotaManager;

    public AdminScheduleController(ScheduleEngine engine, TenantQuotaManager quotaManager) {
        this.engine = engine;
        this.quotaManager = quotaManager;
    }

    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<?> getTenantJobs(@PathVariable String tenantId) {
        return ResponseEntity.ok(engine.getTenantJobs(tenantId));
    }

    @PutMapping("/tenants/{tenantId}/quota")
    public ResponseEntity<?> setQuota(@PathVariable String tenantId,
                                       @RequestBody Map<String, Integer> body) {
        quotaManager.setQuota(tenantId, body.getOrDefault("limit", 10));
        return ResponseEntity.ok(Map.of("tenantId", tenantId, "quota", body.get("limit")));
    }
}
