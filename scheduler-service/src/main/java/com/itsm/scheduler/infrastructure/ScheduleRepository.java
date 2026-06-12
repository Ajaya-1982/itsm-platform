package com.itsm.scheduler.infrastructure;

import com.itsm.scheduler.domain.model.JobExecution;
import com.itsm.scheduler.domain.model.ScheduledJob;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ScheduleRepository {

    private final EntityManager em;

    public ScheduleRepository(EntityManager em) { this.em = em; }

    public ScheduledJob save(ScheduledJob job) { em.persist(job); return job; }
    public ScheduledJob update(ScheduledJob job) { return em.merge(job); }

    public List<ScheduledJob> findActiveByTenantId(String tenantId) {
        return em.createQuery(
                "SELECT j FROM ScheduledJob j WHERE j.tenantId = :tenant AND j.isActive = true",
                ScheduledJob.class).setParameter("tenant", tenantId).getResultList();
    }

    public List<ScheduledJob> findAllByTenantId(String tenantId) {
        return em.createQuery(
                "SELECT j FROM ScheduledJob j WHERE j.tenantId = :tenant ORDER BY j.name",
                ScheduledJob.class).setParameter("tenant", tenantId).getResultList();
    }
}

@Repository
class ExecutionRepository {

    private final EntityManager em;
    public ExecutionRepository(EntityManager em) { this.em = em; }

    public JobExecution save(JobExecution execution) { em.persist(execution); return execution; }

    public List<JobExecution> findByJobNameAndTenantId(String jobName, String tenantId,
                                                        int maxResults) {
        return em.createQuery(
                "SELECT e FROM JobExecution e WHERE e.jobName = :name "
                + "AND e.tenantId = :tenant ORDER BY e.startedAt DESC",
                JobExecution.class)
                .setParameter("name", jobName).setParameter("tenant", tenantId)
                .setMaxResults(maxResults).getResultList();
    }
}
