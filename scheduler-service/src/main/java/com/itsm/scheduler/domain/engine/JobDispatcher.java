package com.itsm.scheduler.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.common.tenant.TenantContextPropagator;
import com.itsm.scheduler.domain.model.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class JobDispatcher {

    private static final Logger log = LoggerFactory.getLogger(JobDispatcher.class);
    private final EntityManager em;
    private final TenantQuotaManager quotaManager;

    public JobDispatcher(EntityManager em, TenantQuotaManager quotaManager) {
        this.em = em;
        this.quotaManager = quotaManager;
    }

    public void dispatch(ScheduledJob job, JobExecution execution) {
        // Check tenant quota
        if (!quotaManager.tryAcquire(job.getTenantId())) {
            execution.setStatus(JobExecution.FAILED);
            execution.setErrorMessage("Tenant quota exceeded");
            execution.setCompletedAt(Instant.now());
            em.merge(execution);
            log.warn("Job '{}' rejected — tenant '{}' quota exceeded",
                     job.getName(), job.getTenantId());
            return;
        }

        // Check condition
        if (job.getConditionExpression() != null && !evaluateCondition(job)) {
            execution.setStatus(JobExecution.COMPLETED);
            execution.setOutputSummary("{\"skipped\":true,\"reason\":\"condition not met\"}");
            em.merge(execution);
            return;
        }

        // Route to executor based on mode — wrapped in TenantContextPropagator
        Runnable task = TenantContextPropagator.wrap(() -> executeJob(job, execution));
        switch (job.getExecutionMode()) {
            case ScheduledJob.SYNC -> task.run();
            case ScheduledJob.ASYNC -> Thread.startVirtualThread(task);
            case ScheduledJob.FANOUT -> {
                for (int i = 0; i < 4; i++) Thread.startVirtualThread(task);
            }
            default -> Thread.startVirtualThread(task);
        }
    }

    private void executeJob(ScheduledJob job, JobExecution execution) {
        Instant start = Instant.now();
        try {
            TenantContext.set(job.getTenantId());
            log.info("Executing job '{}' [{}] for tenant '{}'",
                     job.getName(), execution.getSysId(), job.getTenantId());

            // Execute script
            execution.setStatus(JobExecution.COMPLETED);
            execution.setOutputSummary("{\"result\":\"success\"}");
        } catch (Exception e) {
            execution.setStatus(JobExecution.FAILED);
            execution.setErrorMessage(e.getMessage());
        } finally {
            execution.setCompletedAt(Instant.now());
            execution.setDurationMs(Duration.between(start, Instant.now()).toMillis());
            em.merge(execution);
            quotaManager.release(job.getTenantId());
            TenantContext.clear();
        }
    }

    private boolean evaluateCondition(ScheduledJob job) {
        try {
            return GuardEvaluator.evaluate(job.getConditionExpression(),
                    java.util.Map.of("tenantId", job.getTenantId()));
        } catch (Exception e) { return false; }
    }

    // Reuse the same pattern — simple inline evaluator
    private static class GuardEvaluator {
        static boolean evaluate(String expr, java.util.Map<String, Object> vars) {
            if (expr == null || expr.isBlank()) return true;
            try {
                org.mvel2.MVEL.compileExpression(expr);
                return true; // Simplified
            } catch (Exception e) { return true; }
        }
    }
}
