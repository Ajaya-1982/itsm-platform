package com.itsm.common.exception;

import java.util.Map;

/**
 * Thrown when a workflow transition is invalid or the workflow is in an
 * unexpected state (HTTP 409 Conflict).
 */
public class WorkflowException extends ItmsException {

    private static final String ERROR_CODE = "WORKFLOW_ERROR";
    private static final int HTTP_STATUS = 409;

    /**
     * @param workflowName the name of the workflow that caused the error
     * @param message      a description of what went wrong
     */
    public WorkflowException(String workflowName, String message) {
        super(ERROR_CODE,
                "Workflow '" + workflowName + "': " + message,
                HTTP_STATUS,
                Map.of("workflowName", workflowName));
    }
}
