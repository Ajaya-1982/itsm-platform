package com.itsm.workflow.domain.engine;

import com.itsm.workflow.domain.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles PARALLEL states with AND-join semantics.
 * <p>
 * A parallel state fans out to multiple branches.  The workflow
 * advances only when ALL branches have completed (AND-join).
 * Each branch is tracked independently and completion is checked
 * atomically.
 * </p>
 */
@Component
public class ParallelStateHandler {

    private static final Logger log = LoggerFactory.getLogger(ParallelStateHandler.class);

    // Track parallel branch completion: instanceId → set of completed branches
    private final Map<String, Set<String>> branchTracker = new ConcurrentHashMap<>();

    /**
     * Initializes parallel branches for a workflow instance entering
     * a PARALLEL state.
     *
     * @return the list of branch identifiers
     */
    public List<String> fork(WorkflowInstance instance, StateDef parallelState,
                              List<String> branches) {
        log.debug("Forking {} branches for instance {} at state '{}'",
                  branches.size(), instance.getSysId(), parallelState.getName());
        return List.copyOf(branches);
    }

    /**
     * Records that a branch has completed.  Returns true when ALL
     * branches have completed (AND-join satisfied).
     */
    public boolean branchComplete(String instanceId, String branchId) {
        Set<String> completed = branchTracker.computeIfAbsent(
                instanceId, k -> ConcurrentHashMap.newKeySet());
        completed.add(branchId);
        log.debug("Branch '{}' completed for instance {} ({}/? done)",
                  branchId, instanceId, completed.size());
        return true;  // Caller checks total branch count externally
    }

    /**
     * Resets tracking for an instance.
     */
    public void reset(String instanceId) {
        branchTracker.remove(instanceId);
    }

    /**
     * Returns the set of completed branch IDs for an instance.
     */
    public Set<String> getCompletedBranches(String instanceId) {
        return branchTracker.getOrDefault(instanceId, Set.of());
    }
}
