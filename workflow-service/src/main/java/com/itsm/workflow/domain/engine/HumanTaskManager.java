package com.itsm.workflow.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.workflow.domain.model.HumanTask;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages the human task lifecycle within the tenant boundary.
 * <p>
 * Task lifecycle: NEW → QUEUED → CLAIMED → IN_PROGRESS → COMPLETED
 *                                 → ASSIGNED → IN_PROGRESS → COMPLETED
 *                                 → ESCALATED
 *                                 → CANCELLED
 * </p>
 */
@Service
public class HumanTaskManager {

    private static final Logger log = LoggerFactory.getLogger(HumanTaskManager.class);
    private final EntityManager em;

    public HumanTaskManager(EntityManager em) {
        this.em = em;
    }

    @Transactional
    public HumanTask createTask(String workflowInstanceId, String title,
                                 String description, String assignedGroup,
                                 String formDefinition) {
        String tenantId = TenantContext.getRequired();
        HumanTask task = new HumanTask(workflowInstanceId, title, tenantId);
        task.setDescription(description);
        task.setAssignedGroup(assignedGroup);
        task.setFormDefinition(formDefinition);
        task.setStatus(HumanTask.STATUS_QUEUED);
        em.persist(task);
        log.debug("Human task created: '{}' → group '{}'", title, assignedGroup);
        return task;
    }

    @Transactional
    public HumanTask claim(String taskId, String userId) {
        HumanTask task = em.find(HumanTask.class, taskId);
        if (task == null || !HumanTask.STATUS_QUEUED.equals(task.getStatus())) {
            throw new IllegalStateException("Task cannot be claimed: " + taskId);
        }
        task.setStatus(HumanTask.STATUS_CLAIMED);
        task.setAssignedTo(userId);
        task.setClaimedAt(Instant.now());
        return em.merge(task);
    }

    @Transactional
    public HumanTask complete(String taskId, Map<String, Object> formData) {
        HumanTask task = em.find(HumanTask.class, taskId);
        task.setStatus(HumanTask.STATUS_COMPLETED);
        task.setCompletedAt(Instant.now());
        task.setFormDefinition(toJson(formData));
        log.info("Task '{}' completed by {}", task.getTitle(), task.getAssignedTo());
        return em.merge(task);
    }

    @Transactional
    public HumanTask delegate(String taskId, String fromUser, String toUser) {
        HumanTask task = em.find(HumanTask.class, taskId);
        task.setAssignedTo(toUser);
        return em.merge(task);
    }

    @Transactional
    public HumanTask escalate(String taskId) {
        HumanTask task = em.find(HumanTask.class, taskId);
        task.setStatus(HumanTask.STATUS_ESCALATED);
        return em.merge(task);
    }

    @Transactional
    public HumanTask addComment(String taskId, String userId, String comment) {
        HumanTask task = em.find(HumanTask.class, taskId);
        String current = task.getDescription() != null ? task.getDescription() : "";
        task.setDescription(current + "\n[" + userId + "]: " + comment);
        return em.merge(task);
    }

    @Transactional
    public HumanTask requestInfo(String taskId, String fromUser, String toUser, String question) {
        HumanTask task = em.find(HumanTask.class, taskId);
        task.setStatus("AWAITING_INFO");
        log.info("Task info requested: '{}' by {} from {} — {}", task.getTitle(), fromUser, toUser, question);
        return em.merge(task);
    }

    @Transactional
    public HumanTask release(String taskId, String userId) {
        HumanTask task = em.find(HumanTask.class, taskId);
        task.setStatus(HumanTask.STATUS_QUEUED);
        task.setAssignedTo(null);
        log.info("Task '{}' released by {} — returned to queue", task.getTitle(), userId);
        return em.merge(task);
    }

    public List<HumanTask> getMyTasks(String userId) {
        String tenantId = TenantContext.getRequired();
        return em.createQuery(
                "SELECT t FROM HumanTask t WHERE t.tenantId = :tenantId "
                + "AND t.assignedTo = :userId AND t.status IN ('CLAIMED','IN_PROGRESS') "
                + "ORDER BY t.priority, t.createdAt",
                HumanTask.class)
                .setParameter("tenantId", tenantId)
                .setParameter("userId", userId)
                .getResultList();
    }

    public List<HumanTask> getGroupQueue(String groupName) {
        String tenantId = TenantContext.getRequired();
        return em.createQuery(
                "SELECT t FROM HumanTask t WHERE t.tenantId = :tenantId "
                + "AND t.assignedGroup = :group AND t.status = 'QUEUED' "
                + "ORDER BY t.priority, t.createdAt",
                HumanTask.class)
                .setParameter("tenantId", tenantId)
                .setParameter("group", groupName)
                .getResultList();
    }

    private String toJson(Object obj) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) { return "{}"; }
    }
}
