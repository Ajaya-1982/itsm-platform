package com.itsm.workflow.infrastructure.temporal;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import io.temporal.workflow.QueryMethod;

/**
 * Temporal workflow for SLA timer tracking — fires warning at 75%,
 * breach at 100% of target duration.
 */
@WorkflowInterface
public interface SlaTrackingWorkflow {

    @WorkflowMethod
    String execute(String tenantId, String slaName, String recordId,
                    long targetDurationSeconds);

    @QueryMethod
    String getSlaStatus();

    @QueryMethod
    long getRemainingSeconds();
}
