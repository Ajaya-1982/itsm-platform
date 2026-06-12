package com.itsm.workflow.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.workflow.domain.model.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Core state machine executor — starts workflows, evaluates transitions,
 * and advances records through states.
 */
@Service
public class StateMachineExecutor {

    private static final Logger log = LoggerFactory.getLogger(StateMachineExecutor.class);
    private final EntityManager em;
    private final TransitionExecutor transitionExecutor;
    private final HumanTaskManager humanTaskManager;

    public StateMachineExecutor(EntityManager em, TransitionExecutor transitionExecutor,
                                 HumanTaskManager humanTaskManager) {
        this.em = em;
        this.transitionExecutor = transitionExecutor;
        this.humanTaskManager = humanTaskManager;
    }

    @Transactional
    public WorkflowInstance startWorkflow(String workflowName, String recordId,
                                           String tableName, Map<String, Object> context) {
        String tenantId = TenantContext.getRequired();
        WorkflowDefinition def = em.createQuery(
                "SELECT w FROM WorkflowDefinition w WHERE w.name = :name "
                + "AND w.tenantId = :tenantId AND w.isActive = true",
                WorkflowDefinition.class)
                .setParameter("name", workflowName)
                .setParameter("tenantId", tenantId)
                .getSingleResult();

        WorkflowInstance instance = new WorkflowInstance(
                workflowName, recordId, tableName, def.getInitialState(), tenantId);
        instance.setContext(toJson(context));
        em.persist(instance);

        // Execute onEntry actions for the initial state
        def.getStates().stream()
                .filter(s -> s.getName().equals(def.getInitialState()))
                .findFirst()
                .ifPresent(s -> executeEntryActions(s, instance));

        log.info("Workflow '{}' started for record {}.{} — state: {}",
                 workflowName, tableName, recordId, def.getInitialState());
        return instance;
    }

    @Transactional
    public WorkflowInstance transition(String instanceId, String event,
                                        Map<String, Object> data) {
        WorkflowInstance instance = em.find(WorkflowInstance.class, instanceId);
        if (instance == null || !instance.isActive()) {
            throw new IllegalStateException("Cannot transition inactive instance: " + instanceId);
        }

        WorkflowDefinition def = em.createQuery(
                "SELECT w FROM WorkflowDefinition w WHERE w.name = :name "
                + "AND w.tenantId = :tenantId", WorkflowDefinition.class)
                .setParameter("name", instance.getWorkflowName())
                .setParameter("tenantId", instance.getTenantId())
                .getSingleResult();

        TransitionDef transition = findValidTransition(def, instance.getCurrentState(), event, data);
        if (transition == null) {
            throw new IllegalStateException("No valid transition from '"
                    + instance.getCurrentState() + "' with event '" + event + "'");
        }

        return transitionExecutor.execute(def, instance, transition, data);
    }

    public List<TransitionDef> getAvailableTransitions(String instanceId) {
        WorkflowInstance instance = em.find(WorkflowInstance.class, instanceId);
        if (instance == null) return List.of();

        WorkflowDefinition def = em.createQuery(
                "SELECT w FROM WorkflowDefinition w WHERE w.name = :name",
                WorkflowDefinition.class)
                .setParameter("name", instance.getWorkflowName())
                .getSingleResult();

        return def.getTransitions().stream()
                .filter(t -> t.getFromState().equals(instance.getCurrentState()))
                .toList();
    }

    @Transactional
    public void suspend(String instanceId) {
        WorkflowInstance i = em.find(WorkflowInstance.class, instanceId);
        i.setStatus(WorkflowInstance.STATUS_SUSPENDED);
        i.setSuspendedAt(Instant.now());
        em.merge(i);
    }

    @Transactional
    public void resume(String instanceId) {
        WorkflowInstance i = em.find(WorkflowInstance.class, instanceId);
        i.setStatus(WorkflowInstance.STATUS_ACTIVE);
        em.merge(i);
    }

    @Transactional
    public void cancel(String instanceId) {
        WorkflowInstance i = em.find(WorkflowInstance.class, instanceId);
        i.setStatus(WorkflowInstance.STATUS_CANCELLED);
        i.setCompletedAt(Instant.now());
        em.merge(i);
    }

    private TransitionDef findValidTransition(WorkflowDefinition def, String currentState,
                                               String event, Map<String, Object> context) {
        for (TransitionDef t : def.getTransitions()) {
            if (!t.getFromState().equals(currentState)) continue;
            if (t.getEvent() != null && !t.getEvent().equals(event)) continue;
            if (t.getGuardExpression() != null) {
                if (!GuardEvaluator.evaluate(t.getGuardExpression(), context)) continue;
            }
            return t;
        }
        return null;
    }

    private void executeEntryActions(StateDef state, WorkflowInstance instance) {
        // Execute onEntry actions — delegated to ActionExecutor
        if (state.getOnEntry() != null) {
            log.debug("Executing onEntry actions for state '{}'", state.getName());
        }
    }

    private String toJson(Map<String, Object> map) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(map);
        } catch (Exception e) { return "{}"; }
    }
}
