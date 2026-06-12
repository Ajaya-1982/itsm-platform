package com.itsm.integration.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.integration.domain.model.Integration;
import com.itsm.integration.domain.model.IntegrationExecution;
import com.itsm.integration.domain.service.IntegrationEngine;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/integrations")
@TenantScoped
public class IntegrationController {

    private final IntegrationEngine engine;
    private final EntityManager em;

    public IntegrationController(IntegrationEngine engine, EntityManager em) {
        this.engine = engine;
        this.em = em;
    }

    @GetMapping
    public ResponseEntity<List<Integration>> listIntegrations() {
        return ResponseEntity.ok(em.createQuery(
                "SELECT i FROM Integration i WHERE i.tenantId = :tenant",
                Integration.class)
                .setParameter("tenant", TenantContext.getRequired())
                .getResultList());
    }

    @PostMapping
    public ResponseEntity<Integration> register(@RequestBody Integration integration) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(engine.register(integration));
    }

    @PostMapping("/{name}/execute")
    public ResponseEntity<IntegrationExecution> execute(@PathVariable String name,
                                                          @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(engine.execute(name,
                body.getOrDefault("payload", "{}")));
    }

    @GetMapping("/{name}/health")
    public ResponseEntity<?> healthCheck(@PathVariable String name) {
        boolean healthy = engine.healthCheck(name);
        return ResponseEntity.ok(Map.of("integration", name, "healthy", healthy));
    }

    @GetMapping("/executions/{integrationName}")
    public ResponseEntity<List<IntegrationExecution>> executionHistory(
            @PathVariable String integrationName) {
        return ResponseEntity.ok(em.createQuery(
                "SELECT e FROM IntegrationExecution e WHERE e.integrationId IN "
                + "(SELECT i.sysId FROM Integration i WHERE i.name = :name AND i.tenantId = :tenant) "
                + "ORDER BY e.startedAt DESC",
                IntegrationExecution.class)
                .setParameter("name", integrationName)
                .setParameter("tenant", TenantContext.getRequired())
                .setMaxResults(50)
                .getResultList());
    }
}
