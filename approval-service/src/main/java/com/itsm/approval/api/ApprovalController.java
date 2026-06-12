package com.itsm.approval.api;

import com.itsm.approval.domain.model.*;
import com.itsm.approval.domain.service.ApprovalEngine;
import com.itsm.approval.infrastructure.ApprovalRepository;
import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/approvals")
@TenantScoped
public class ApprovalController {

    private final ApprovalEngine engine;
    private final ApprovalRepository repository;

    public ApprovalController(ApprovalEngine engine, ApprovalRepository repository) {
        this.engine = engine;
        this.repository = repository;
    }

    @GetMapping("/definitions")
    public ResponseEntity<List<ApprovalDefinition>> listDefinitions() {
        return ResponseEntity.ok(repository.findDefsByTenant(TenantContext.getRequired()));
    }

    @PostMapping("/definitions")
    public ResponseEntity<ApprovalDefinition> createDefinition(
            @RequestBody ApprovalDefinition def) {
        def.setTenantId(TenantContext.getRequired());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(repository.saveDef(def));
    }

    @PostMapping("/start")
    public ResponseEntity<ApprovalRequest> start(@RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                engine.startApproval(body.get("definitionName"),
                        body.get("recordId"), body.get("tableName")));
    }

    @PostMapping("/{requestId}/approve")
    public ResponseEntity<ApprovalRequest> approve(@PathVariable String requestId,
                                                    @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(engine.approve(requestId,
                body.get("approverId"), body.get("approverName"),
                body.get("comments")));
    }

    @PostMapping("/{requestId}/reject")
    public ResponseEntity<ApprovalRequest> reject(@PathVariable String requestId,
                                                   @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(engine.reject(requestId,
                body.get("approverId"), body.get("approverName"),
                body.get("reason")));
    }

    @PostMapping("/{requestId}/escalate")
    public ResponseEntity<ApprovalRequest> escalate(@PathVariable String requestId) {
        return ResponseEntity.ok(engine.escalate(requestId));
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<ApprovalRequest> getStatus(@PathVariable String requestId) {
        return ResponseEntity.ok(engine.getStatus(requestId));
    }

    @GetMapping("/history")
    public ResponseEntity<List<ApprovalRequest>> history() {
        return ResponseEntity.ok(repository.findRequestsByTenant(TenantContext.getRequired()));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ApprovalRequest>> pending() {
        return ResponseEntity.ok(repository.findPendingByTenant(TenantContext.getRequired()));
    }
}
