package com.itsm.metadata.api;

import com.itsm.common.annotation.CrossTenant;
import com.itsm.metadata.domain.model.SchemaCloneRequest;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TenantSchemaSnapshot;
import com.itsm.metadata.domain.service.TenantSchemaManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Platform-admin endpoints for cross-tenant schema management.
 * <p>
 * All endpoints require the {@code PLATFORM_ADMIN} role.  The target
 * tenant is always explicit in the path — the caller is responsible
 * for specifying which tenant to operate on.
 * </p>
 */
@RestController
@RequestMapping("/api/admin")
@CrossTenant
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class TenantSchemaController {

    private final TenantSchemaManager tenantSchemaManager;

    public TenantSchemaController(TenantSchemaManager tenantSchemaManager) {
        this.tenantSchemaManager = tenantSchemaManager;
    }

    @PostMapping("/tenants/{tenantId}/schema/provision")
    public ResponseEntity<List<SysTable>> provisionBaseSchema(@PathVariable String tenantId) {
        List<SysTable> tables = tenantSchemaManager.provisionBaseSchema(tenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(tables);
    }

    @PostMapping("/tenants/{tenantId}/schema/clone")
    public ResponseEntity<List<SysTable>> cloneSchema(
            @PathVariable String tenantId,
            @RequestBody SchemaCloneRequest request) {
        List<SysTable> cloned = tenantSchemaManager.cloneSchema(
                request.sourceTenant(), tenantId, request.tablesToClone());
        return ResponseEntity.ok(cloned);
    }

    @GetMapping("/tenants/{tenantId}/schema/export")
    public ResponseEntity<TenantSchemaSnapshot> exportSchema(@PathVariable String tenantId) {
        return ResponseEntity.ok(tenantSchemaManager.exportTenantSchema(tenantId));
    }

    @PostMapping("/tenants/{tenantId}/schema/import")
    public ResponseEntity<List<SysTable>> importSchema(
            @PathVariable String tenantId,
            @RequestBody TenantSchemaSnapshot snapshot) {
        return ResponseEntity.ok(tenantSchemaManager.importTenantSchema(snapshot));
    }

    @GetMapping("/tenants/{tenantId}/schema/diff")
    public ResponseEntity<Map<String, Object>> diffSchema(
            @PathVariable String tenantId,
            @RequestParam String otherTenant) {
        List<String> diffs = tenantSchemaManager.diffSchemas(tenantId, otherTenant);
        return ResponseEntity.ok(Map.of(
                "tenantA", tenantId,
                "tenantB", otherTenant,
                "differences", diffs
        ));
    }
}
