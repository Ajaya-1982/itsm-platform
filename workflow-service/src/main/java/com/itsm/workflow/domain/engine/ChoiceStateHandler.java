package com.itsm.workflow.domain.engine;

import com.itsm.workflow.domain.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Handles CHOICE (XOR-split) states — evaluates conditions and
 * selects exactly one outgoing transition.
 * <p>
 * A choice state has multiple outgoing transitions, each with a
 * guard expression.  The first transition with a satisfied guard
 * is selected.  If no guard matches and a default (unguarded)
 * transition exists, that one is used.
 * </p>
 */
@Component
public class ChoiceStateHandler {

    private static final Logger log = LoggerFactory.getLogger(ChoiceStateHandler.class);

    /**
     * Evaluates all outgoing transitions from a CHOICE state and
     * returns the first one whose guard is satisfied.
     *
     * @param transitions outgoing transitions from the choice state
     * @param context     workflow context + record data
     * @return the selected transition, or null if none match
     */
    public TransitionDef evaluate(List<TransitionDef> transitions,
                                   Map<String, Object> context) {
        TransitionDef defaultTransition = null;

        for (TransitionDef t : transitions) {
            if (t.getGuardExpression() == null || t.getGuardExpression().isBlank()) {
                defaultTransition = t;  // Unguarded — fallback
                continue;
            }
            if (GuardEvaluator.evaluate(t.getGuardExpression(), context)) {
                log.debug("Choice: selected transition '{}' → '{}'",
                          t.getFromState(), t.getToState());
                return t;
            }
        }

        if (defaultTransition != null) {
            log.debug("Choice: using default transition → '{}'",
                      defaultTransition.getToState());
            return defaultTransition;
        }

        log.warn("Choice: no matching transition found");
        return null;
    }

    /**
     * Returns true if the given state is a choice state.
     */
    public boolean isChoiceState(StateDef state) {
        return state != null && StateDef.TYPE_CHOICE.equals(state.getStateType());
    }

    /**
     * Returns true if the given state is a parallel state.
     */
    public boolean isParallelState(StateDef state) {
        return state != null && StateDef.TYPE_PARALLEL.equals(state.getStateType());
    }
}
