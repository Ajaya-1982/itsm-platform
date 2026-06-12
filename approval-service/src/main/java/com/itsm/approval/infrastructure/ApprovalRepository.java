package com.itsm.approval.infrastructure;

import com.itsm.approval.domain.model.ApprovalDefinition;
import com.itsm.approval.domain.model.ApprovalRequest;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ApprovalRepository {

    private final EntityManager em;

    public ApprovalRepository(EntityManager em) { this.em = em; }

    public ApprovalDefinition saveDef(ApprovalDefinition def) { em.persist(def); return def; }

    public List<ApprovalDefinition> findDefsByTenant(String tenantId) {
        return em.createQuery(
                "SELECT d FROM ApprovalDefinition d WHERE d.tenantId = :tenant",
                ApprovalDefinition.class).setParameter("tenant", tenantId).getResultList();
    }

    public List<ApprovalRequest> findRequestsByTenant(String tenantId) {
        return em.createQuery(
                "SELECT r FROM ApprovalRequest r WHERE r.tenantId = :tenant "
                + "ORDER BY r.startedAt DESC",
                ApprovalRequest.class).setParameter("tenant", tenantId).getResultList();
    }

    public List<ApprovalRequest> findPendingByTenant(String tenantId) {
        return em.createQuery(
                "SELECT r FROM ApprovalRequest r WHERE r.tenantId = :tenant "
                + "AND r.status = 'PENDING' ORDER BY r.startedAt ASC",
                ApprovalRequest.class).setParameter("tenant", tenantId).getResultList();
    }
}
