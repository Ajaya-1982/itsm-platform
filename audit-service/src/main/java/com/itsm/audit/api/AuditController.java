package com.itsm.audit.api;

import com.itsm.audit.domain.model.AuditEntry;
import com.itsm.audit.domain.model.AuditQuery;
import com.itsm.audit.domain.service.AuditService;
import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.model.PagedResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/audit")
@TenantScoped
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping("/{tableName}/{recordId}")
    public ResponseEntity<List<AuditEntry>> getTrail(
            @PathVariable String tableName,
            @PathVariable String recordId) {
        return ResponseEntity.ok(auditService.getTrail(tableName, recordId));
    }

    @PostMapping("/query")
    public ResponseEntity<PagedResult<AuditEntry>> queryAudits(
            @RequestBody AuditQuery query) {
        return ResponseEntity.ok(auditService.queryAudits(query));
    }

    @GetMapping("/user/{changedBy}")
    public ResponseEntity<PagedResult<AuditEntry>> getByUser(
            @PathVariable String changedBy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(auditService.getChangesByUser(changedBy, page, size));
    }

    @GetMapping("/{tableName}/field/{fieldName}")
    public ResponseEntity<?> getByField(
            @PathVariable String tableName,
            @PathVariable String fieldName) {
        return ResponseEntity.ok(
                auditService.getChangesByField(tableName, fieldName));
    }

    @PostMapping("/export")
    public ResponseEntity<byte[]> exportAudits(
            @RequestBody AuditQuery query,
            @RequestParam(defaultValue = "JSON") String format) {
        byte[] data = auditService.export(query, format);
        String filename = "audit_export." + (format.equals("CSV") ? "csv" : "json");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=" + filename)
                .contentType(format.equals("CSV")
                        ? new MediaType("text", "csv")
                        : MediaType.APPLICATION_JSON)
                .body(data);
    }
}
