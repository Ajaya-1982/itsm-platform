package com.itsm.workflow.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.workflow.domain.engine.StateMachineExecutor;
import com.itsm.workflow.domain.engine.TenantWorkflowManager;
import com.itsm.workflow.domain.model.*;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workflows")
@TenantScoped
public class WorkflowController {

    private final StateMachineExecutor executor;
    private final TenantWorkflowManager tenantWorkflowManager;
    private final EntityManager em;

    public WorkflowController(StateMachineExecutor executor,
                               TenantWorkflowManager tenantWorkflowManager,
                               EntityManager em) {
        this.executor = executor;
        this.tenantWorkflowManager = tenantWorkflowManager;
        this.em = em;
    }

    @GetMapping
    public ResponseEntity<List<WorkflowDefinition>> listDefinitions() {
        return ResponseEntity.ok(
                tenantWorkflowManager.getTenantWorkflows(TenantContext.getRequired()));
    }

    @PostMapping
    public ResponseEntity<WorkflowDefinition> createDefinition(
            @RequestBody WorkflowDefinition definition) {
        definition.setTenantId(TenantContext.getRequired());
        em.persist(definition);
        return ResponseEntity.status(HttpStatus.CREATED).body(definition);
    }

    @PostMapping("/{workflowName}/start")
    public ResponseEntity<WorkflowInstance> startWorkflow(
            @PathVariable String workflowName,
            @RequestBody StartRequest request) {
        WorkflowInstance instance = executor.startWorkflow(
                workflowName, request.recordId(), request.tableName(), request.context());
        return ResponseEntity.status(HttpStatus.CREATED).body(instance);
    }

    @PostMapping("/instances/{instanceId}/transition")
    public ResponseEntity<WorkflowInstance> transition(
            @PathVariable String instanceId,
            @RequestBody TransitionRequest request) {
        return ResponseEntity.ok(
                executor.transition(instanceId, request.event(), request.data()));
    }

    @GetMapping("/instances/{instanceId}")
    public ResponseEntity<WorkflowInstance> getInstance(@PathVariable String instanceId) {
        return ResponseEntity.ok(em.find(WorkflowInstance.class, instanceId));
    }

    @GetMapping("/instances/{instanceId}/transitions")
    public ResponseEntity<List<TransitionDef>> getAvailableTransitions(
            @PathVariable String instanceId) {
        return ResponseEntity.ok(executor.getAvailableTransitions(instanceId));
    }

    @PostMapping("/instances/{instanceId}/suspend")
    public ResponseEntity<?> suspend(@PathVariable String instanceId) {
        executor.suspend(instanceId);
        return ResponseEntity.ok(Map.of("status", "SUSPENDED"));
    }

    @PostMapping("/instances/{instanceId}/resume")
    public ResponseEntity<?> resume(@PathVariable String instanceId) {
        executor.resume(instanceId);
        return ResponseEntity.ok(Map.of("status", "ACTIVE"));
    }

    @PostMapping("/instances/{instanceId}/cancel")
    public ResponseEntity<?> cancel(@PathVariable String instanceId) {
        executor.cancel(instanceId);
        return ResponseEntity.ok(Map.of("status", "CANCELLED"));
    }

    public record StartRequest(String recordId, String tableName,
                                Map<String, Object> context) {}
    public record TransitionRequest(String event, Map<String, Object> data) {}
}
