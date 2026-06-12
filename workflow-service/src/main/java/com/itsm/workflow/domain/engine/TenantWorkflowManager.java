package com.itsm.workflow.domain.engine;

import com.itsm.workflow.domain.model.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Provisions default workflows when a new tenant is created.
 */
@Service
public class TenantWorkflowManager {

    private static final Logger log = LoggerFactory.getLogger(TenantWorkflowManager.class);
    private final EntityManager em;

    public TenantWorkflowManager(EntityManager em) {
        this.em = em;
    }

    @Transactional
    public void provisionDefaultWorkflows(String tenantId) {
        log.info("Provisioning default workflows for tenant '{}'", tenantId);

        // Incident Management workflow
        WorkflowDefinition incidentWf = new WorkflowDefinition(
                "IncidentManagement", "incident", "New", tenantId);
        incidentWf.setDescription("Standard incident lifecycle");

        StateDef newState = new StateDef("New", StateDef.TYPE_INITIAL, incidentWf, tenantId);
        StateDef inProgress = new StateDef("In Progress", StateDef.TYPE_NORMAL, incidentWf, tenantId);
        StateDef resolved = new StateDef("Resolved", StateDef.TYPE_NORMAL, incidentWf, tenantId);
        StateDef closed = new StateDef("Closed", StateDef.TYPE_FINAL, incidentWf, tenantId);

        incidentWf.setStates(List.of(newState, inProgress, resolved, closed));

        TransitionDef t1 = new TransitionDef("New", "In Progress", incidentWf, tenantId);
        t1.setLabel("Start Work");
        TransitionDef t2 = new TransitionDef("In Progress", "Resolved", incidentWf, tenantId);
        t2.setLabel("Resolve");
        TransitionDef t3 = new TransitionDef("Resolved", "Closed", incidentWf, tenantId);
        t3.setLabel("Close");
        TransitionDef t4 = new TransitionDef("Resolved", "In Progress", incidentWf, tenantId);
        t4.setLabel("Reopen");

        incidentWf.setTransitions(List.of(t1, t2, t3, t4));

        em.persist(incidentWf);
        log.info("Default workflows provisioned for tenant '{}'", tenantId);
    }

    public List<WorkflowDefinition> getTenantWorkflows(String tenantId) {
        return em.createQuery(
                "SELECT w FROM WorkflowDefinition w WHERE w.tenantId = :tenantId",
                WorkflowDefinition.class)
                .setParameter("tenantId", tenantId)
                .getResultList();
    }
}
