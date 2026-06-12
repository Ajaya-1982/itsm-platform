package com.itsm.integration.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.integration.domain.model.*;
import com.itsm.integration.infrastructure.IntegrationAuthManager;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Map;
import java.time.Instant;

@Service
public class IntegrationEngine {

    private static final Logger log = LoggerFactory.getLogger(IntegrationEngine.class);
    private final EntityManager em;
    private final IntegrationAuthManager authManager;

    public IntegrationEngine(EntityManager em, IntegrationAuthManager authManager) {
        this.em = em;
        this.authManager = authManager;
    }

    @Transactional
    public IntegrationExecution execute(String integrationName, String payload) {
        String tenantId = TenantContext.getRequired();
        Integration integration = em.createQuery(
                "SELECT i FROM Integration i WHERE i.name = :name AND i.tenantId = :tenant",
                Integration.class)
                .setParameter("name", integrationName)
                .setParameter("tenant", tenantId)
                .getSingleResult();

        IntegrationExecution execution = new IntegrationExecution(
                integration.getSysId(), tenantId);

        try {
            Map<String, String> auth = authManager.resolveCredentials(integration);
            log.info("Executing integration '{}' [type={}, tenant={}]",
                     integrationName, integration.getType(), tenantId);

            // Production: Apache Camel producer template or RestTemplate/gRPC client
            execution.setStatus(IntegrationExecution.COMPLETED);
            execution.setCompletedAt(Instant.now());
            execution.setDurationMs(Duration.between(execution.getStartedAt(),
                    Instant.now()).toMillis());
            execution.setResult("{\"status\":\"ok\"}");
        } catch (Exception e) {
            execution.setStatus(IntegrationExecution.FAILED);
            execution.setErrorMessage(e.getMessage());
            log.error("Integration '{}' failed: {}", integrationName, e.getMessage());
        }

        em.persist(execution);
        return execution;
    }

    @Transactional
    public Integration register(Integration integration) {
        integration.setTenantId(TenantContext.getRequired());
        em.persist(integration);
        log.info("Integration '{}' [type={}] registered for tenant '{}'",
                 integration.getName(), integration.getType(), integration.getTenantId());
        return integration;
    }

    public boolean healthCheck(String integrationName) {
        String tenantId = TenantContext.getRequired();
        try {
            Integration integration = em.createQuery(
                    "SELECT i FROM Integration i WHERE i.name = :name AND i.tenantId = :tenant",
                    Integration.class)
                    .setParameter("name", integrationName)
                    .setParameter("tenant", tenantId)
                    .getSingleResult();
            return integration.isActive();
        } catch (Exception e) {
            return false;
        }
    }
}
