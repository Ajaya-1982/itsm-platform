package com.itsm.workflow.infrastructure.temporal;

import io.temporal.workflow.*;

/**
 * Temporal Workflow for durable multi-level approval processes.
 * <p>
 * Survives service restarts.  Accepts approve/reject signals and
 * exposes status queries.  Tenant context is stored in the workflow
 * memo for cross-service propagation.
 * </p>
 */
@WorkflowInterface
public interface ApprovalWorkflow {

    /** The main workflow method — blocks until approved or rejected. */
    @WorkflowMethod
    String execute(String tenantId, String recordId, String approvalConfigJson);

    /** Signal: an approver approves. */
    @SignalMethod
    void approve(String approverId, String comments);

    /** Signal: an approver rejects. */
    @SignalMethod
    void reject(String approverId, String reason);

    /** Query: current approval status. */
    @QueryMethod
    String getStatus();

    /** Query: list of pending approvers. */
    @QueryMethod
    String getPendingApprovers();
}
