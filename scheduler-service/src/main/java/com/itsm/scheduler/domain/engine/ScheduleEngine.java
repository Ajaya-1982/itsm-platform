package com.itsm.scheduler.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.scheduler.domain.model.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class ScheduleEngine {

    private static final Logger log = LoggerFactory.getLogger(ScheduleEngine.class);
    private final EntityManager em;
    private final JobDispatcher dispatcher;

    public ScheduleEngine(EntityManager em, JobDispatcher dispatcher) {
        this.em = em;
        this.dispatcher = dispatcher;
    }

    @Transactional
    public ScheduledJob registerJob(ScheduledJob job) {
        job.setTenantId(TenantContext.getRequired());
        em.persist(job);
        log.info("Job '{}' registered for tenant '{}' (mode={}, schedule={})",
                 job.getName(), job.getTenantId(), job.getExecutionMode(), job.getSchedule());
        return job;
    }

    @Transactional
    public void unregister(String jobId) {
        ScheduledJob job = em.find(ScheduledJob.class, jobId);
        if (job != null) {
            job.setActive(false);
            em.merge(job);
        }
    }

    @Transactional
    public void pause(String jobId) {
        ScheduledJob job = em.find(ScheduledJob.class, jobId);
        if (job != null) { job.setActive(false); em.merge(job); }
    }

    @Transactional
    public void resume(String jobId) {
        ScheduledJob job = em.find(ScheduledJob.class, jobId);
        if (job != null) { job.setActive(true); em.merge(job); }
    }

    @Transactional
    public JobExecution trigger(String jobId) {
        ScheduledJob job = em.find(ScheduledJob.class, jobId);
        if (job == null) throw new IllegalArgumentException("Job not found: " + jobId);

        JobExecution execution = new JobExecution(job.getName(), "ADHOC", job.getTenantId());
        execution.setStartedAt(Instant.now());
        execution.setStatus(JobExecution.RUNNING);
        em.persist(execution);

        dispatcher.dispatch(job, execution);
        return execution;
    }

    @Transactional
    public void registerTenantDefaults(String tenantId) {
        log.info("Provisioning default jobs for tenant '{}'", tenantId);

        ScheduledJob cleanup = new ScheduledJob("daily-cleanup", "0 0 3 * * ?",
                ScheduledJob.BATCH, tenantId);
        cleanup.setScript("cleanupExpiredRecords()");
        em.persist(cleanup);

        ScheduledJob report = new ScheduledJob("weekly-report", "0 0 8 * * MON",
                ScheduledJob.ASYNC, tenantId);
        report.setScript("generateWeeklyReport()");
        em.persist(report);
    }

    public List<ScheduledJob> getTenantJobs(String tenantId) {
        return em.createQuery(
                "SELECT j FROM ScheduledJob j WHERE j.tenantId = :tenant ORDER BY j.name",
                ScheduledJob.class)
                .setParameter("tenant", tenantId)
                .getResultList();
    }
}
