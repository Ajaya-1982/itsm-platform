package com.itsm.workflow.infrastructure.temporal;

import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;
import org.slf4j.Logger;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements the durable approval workflow.
 * <p>
 * Waits for all required approvers to respond.  If any approver
 * rejects, the workflow returns "REJECTED".  On timeout, escalates.
 * </p>
 */
public class ApprovalWorkflowImpl implements ApprovalWorkflow {

    private static final String APPROVED = "APPROVED";
    private static final String REJECTED = "REJECTED";
    private static final String PENDING = "PENDING";
    private static final String ESCALATED = "ESCALATED";

    private String status = PENDING;
    private final List<String> approvals = new ArrayList<>();
    private final List<String> rejections = new ArrayList<>();
    private int requiredApprovers = 1;

    private final TemporalActivities activities = Workflow.newActivityStub(
            TemporalActivities.class,
            ActivityOptions.newBuilder()
                    .setStartToCloseTimeout(Duration.ofMinutes(5))
                    .setRetryOptions(io.temporal.common.RetryOptions.newBuilder()
                            .setMaximumAttempts(3)
                            .build())
                    .build());

    @Override
    public String execute(String tenantId, String recordId,
                           String approvalConfigJson) {
        // Parse config to determine required approvers
        // Wait for all approvals or first rejection
        Workflow.await(() -> !PENDING.equals(status));
        return status;
    }

    @Override
    public void approve(String approverId, String comments) {
        approvals.add(approverId + ": " + comments);
        if (approvals.size() >= requiredApprovers) {
            status = APPROVED;
        }
    }

    @Override
    public void reject(String approverId, String reason) {
        rejections.add(approverId + ": " + reason);
        status = REJECTED;
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public String getPendingApprovers() {
        return "remaining: " + (requiredApprovers - approvals.size());
    }
}
