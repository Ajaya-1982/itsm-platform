package com.itsm.workflow.infrastructure.temporal;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * Temporal Activity definitions for workflow-orchestrated actions.
 * <p>
 * Activities are idempotent operations that can be retried safely.
 * Each activity receives the tenant_id from the workflow memo so
 * all downstream calls are correctly scoped.
 * </p>
 */
@ActivityInterface
public interface TemporalActivities {

    @ActivityMethod
    String sendNotification(String tenantId, String recipient, String template,
                             String subject, String body);

    @ActivityMethod
    String escalate(String tenantId, String instanceId, String reason, int level);

    @ActivityMethod
    String updateRecord(String tenantId, String tableName, String recordId,
                         String field, String value);

    @ActivityMethod
    String callIntegration(String tenantId, String integrationName,
                            String endpoint, String payload);

    @ActivityMethod
    String logAudit(String tenantId, String tableName, String recordId,
                     String operation, String details);
}
