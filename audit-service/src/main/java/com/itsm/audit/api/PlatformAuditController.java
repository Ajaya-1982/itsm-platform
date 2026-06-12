package com.itsm.audit.api;

import com.itsm.audit.domain.service.TenantAuditExportService;
import com.itsm.common.annotation.CrossTenant;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Platform-admin cross-tenant audit access for compliance and
 * deprovisioning operations.
 */
@RestController
@RequestMapping("/api/admin/audit")
@CrossTenant
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class PlatformAuditController {

    private final TenantAuditExportService exportService;

    public PlatformAuditController(TenantAuditExportService exportService) {
        this.exportService = exportService;
    }

    @PostMapping("/tenants/{tenantId}/export")
    public ResponseEntity<?> exportTenantAudit(@PathVariable String tenantId) {
        long count = exportService.exportTenantAuditData(tenantId);
        return ResponseEntity.ok(Map.of(
                "tenantId", tenantId,
                "entriesExported", count,
                "status", "EXPORTED"
        ));
    }

    @DeleteMapping("/tenants/{tenantId}")
    public ResponseEntity<?> purgeTenantAudit(@PathVariable String tenantId) {
        exportService.purgeTenantData(tenantId);
        return ResponseEntity.ok(Map.of(
                "tenantId", tenantId,
                "status", "PURGED"
        ));
    }
}
