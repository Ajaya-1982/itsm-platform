package com.itsm.workflow.api;

import com.itsm.common.annotation.CrossTenant;
import com.itsm.workflow.domain.model.WorkflowDefinition;
import com.itsm.workflow.domain.model.WorkflowInstance;
import jakarta.persistence.EntityManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/workflows")
@CrossTenant
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class AdminWorkflowController {

    private final EntityManager em;

    public AdminWorkflowController(EntityManager em) {
        this.em = em;
    }

    @GetMapping("/tenants/{tenantId}")
    public ResponseEntity<List<WorkflowDefinition>> listTenantWorkflows(
            @PathVariable String tenantId) {
        return ResponseEntity.ok(em.createQuery(
                "SELECT w FROM WorkflowDefinition w WHERE w.tenantId = :tenantId",
                WorkflowDefinition.class)
                .setParameter("tenantId", tenantId)
                .getResultList());
    }

    @GetMapping("/tenants/{tenantId}/instances")
    public ResponseEntity<List<WorkflowInstance>> listTenantInstances(
            @PathVariable String tenantId,
            @RequestParam(defaultValue = "ACTIVE") String status) {
        return ResponseEntity.ok(em.createQuery(
                "SELECT i FROM WorkflowInstance i WHERE i.tenantId = :tenantId "
                + "AND i.status = :status",
                WorkflowInstance.class)
                .setParameter("tenantId", tenantId)
                .setParameter("status", status)
                .getResultList());
    }
}
