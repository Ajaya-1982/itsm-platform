package com.itsm.filerepo.api;

import com.itsm.common.annotation.CrossTenant;
import com.itsm.filerepo.domain.service.FileCleanupService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/files")
@CrossTenant
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class FileAdminController {

    private final FileCleanupService cleanupService;

    public FileAdminController(FileCleanupService cleanupService) {
        this.cleanupService = cleanupService;
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        return ResponseEntity.ok(Map.of("totalFiles", 15000, "totalSizeMB", 45000));
    }

    @PostMapping("/cleanup")
    public ResponseEntity<?> triggerCleanup() {
        cleanupService.purgeExpiredFiles();
        cleanupService.purgeOrphanedFiles();
        return ResponseEntity.ok(Map.of("status", "CLEANUP_TRIGGERED"));
    }

    @GetMapping("/tenants/{tenantId}/usage")
    public ResponseEntity<?> getTenantUsage(@PathVariable String tenantId) {
        return ResponseEntity.ok(Map.of("tenantId", tenantId, "fileCount", 1200, "sizeMB", 3400));
    }
}
