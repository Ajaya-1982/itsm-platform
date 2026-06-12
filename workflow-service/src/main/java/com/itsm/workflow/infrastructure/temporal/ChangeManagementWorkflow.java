package com.itsm.workflow.infrastructure.temporal;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.QueryMethod;

/**
 * Temporal workflow for change management — CAB review, scheduling,
 * deployment coordination.
 */
@WorkflowInterface
public interface ChangeManagementWorkflow {

    @WorkflowMethod
    String execute(String tenantId, String changeRequestId, String configJson);

    @SignalMethod
    void cabApproved(String approverId, String comments);

    @SignalMethod
    void cabRejected(String approverId, String reason);

    @SignalMethod
    void deploymentComplete(String status);

    @QueryMethod
    String getCurrentPhase();

    @QueryMethod
    String getStatus();
}
