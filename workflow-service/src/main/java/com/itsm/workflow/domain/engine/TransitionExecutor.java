package com.itsm.workflow.domain.engine;

import com.itsm.workflow.domain.model.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
public class TransitionExecutor {

    private static final Logger log = LoggerFactory.getLogger(TransitionExecutor.class);
    private final EntityManager em;
    private final ActionExecutor actionExecutor;

    public TransitionExecutor(EntityManager em, ActionExecutor actionExecutor) {
        this.em = em;
        this.actionExecutor = actionExecutor;
    }

    public WorkflowInstance execute(WorkflowDefinition def, WorkflowInstance instance,
                                     TransitionDef transition, Map<String, Object> data) {
        // 1. Execute onExit actions for current state
        def.getStates().stream()
                .filter(s -> s.getName().equals(instance.getCurrentState()))
                .findFirst()
                .ifPresent(s -> actionExecutor.executeActions(s.getOnExit(), instance, data));

        // 2. Execute transition actions
        actionExecutor.executeActions(transition.getActions(), instance, data);

        // 3. Update state
        String previousState = instance.getCurrentState();
        instance.setCurrentState(transition.getToState());
        updateStateHistory(instance, previousState);

        // 4. Execute onEntry actions for new state
        def.getStates().stream()
                .filter(s -> s.getName().equals(transition.getToState()))
                .findFirst()
                .ifPresent(s -> actionExecutor.executeActions(s.getOnEntry(), instance, data));

        // 5. If final state, complete the workflow
        def.getStates().stream()
                .filter(s -> s.getName().equals(transition.getToState()) && s.isFinal())
                .findFirst()
                .ifPresent(s -> {
                    instance.setStatus(WorkflowInstance.STATUS_COMPLETED);
                    instance.setCompletedAt(Instant.now());
                });

        em.merge(instance);
        log.info("Transition: {} → {} [{}] for instance {}",
                 previousState, transition.getToState(),
                 transition.getEvent(), instance.getSysId());
        return instance;
    }

    private void updateStateHistory(WorkflowInstance instance, String previousState) {
        // Append to state history JSON array
        String history = instance.getStateHistory();
        String entry = "{\"from\":\"" + previousState + "\","
                + "\"to\":\"" + instance.getCurrentState() + "\","
                + "\"at\":\"" + Instant.now() + "\"}";
        if (history == null || history.isBlank() || "[]".equals(history)) {
            instance.setStateHistory("[" + entry + "]");
        } else {
            instance.setStateHistory(history.substring(0, history.length() - 1)
                    + "," + entry + "]");
        }
    }
}
