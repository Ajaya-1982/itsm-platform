package com.itsm.audit.infrastructure;

import com.itsm.audit.domain.model.AuditEntry;
import com.itsm.audit.domain.model.AuditQuery;
import com.itsm.audit.domain.model.FieldChange;
import com.itsm.common.model.PagedResult;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Repository
public class AuditRepository {

    private final EntityManager em;

    public AuditRepository(EntityManager em) {
        this.em = em;
    }

    public AuditEntry save(AuditEntry entry) {
        em.persist(entry);
        return entry;
    }

    public List<AuditEntry> findByTableNameAndRecordIdAndTenantIdOrderByChangedOnDesc(
            String tableName, String recordId, String tenantId) {
        return em.createQuery(
                "SELECT a FROM AuditEntry a WHERE a.tableName = :tableName "
                + "AND a.recordId = :recordId AND a.tenantId = :tenantId "
                + "ORDER BY a.changedOn DESC", AuditEntry.class)
                .setParameter("tableName", tableName)
                .setParameter("recordId", recordId)
                .setParameter("tenantId", tenantId)
                .getResultList();
    }

    public PagedResult<AuditEntry> query(AuditQuery query, String tenantId) {
        // Build dynamic query from query parameters
        var cb = em.getCriteriaBuilder();
        var cq = cb.createQuery(AuditEntry.class);
        var root = cq.from(AuditEntry.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get("tenantId"), tenantId));

        if (query.tableName() != null) {
            predicates.add(cb.equal(root.get("tableName"), query.tableName()));
        }
        if (query.recordId() != null) {
            predicates.add(cb.equal(root.get("recordId"), query.recordId()));
        }
        if (query.operation() != null) {
            predicates.add(cb.equal(root.get("operation"), query.operation()));
        }
        if (query.changedBy() != null) {
            predicates.add(cb.equal(root.get("changedBy"), query.changedBy()));
        }
        if (query.fromDate() != null) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("changedOn"), query.fromDate()));
        }
        if (query.toDate() != null) {
            predicates.add(cb.lessThanOrEqualTo(root.get("changedOn"), query.toDate()));
        }

        cq.where(predicates.toArray(new Predicate[0]));

        // Sort
        if ("ASC".equalsIgnoreCase(query.sortDirection())) {
            cq.orderBy(cb.asc(root.get(query.sortField())));
        } else {
            cq.orderBy(cb.desc(root.get(query.sortField())));
        }

        TypedQuery<AuditEntry> tq = em.createQuery(cq);
        tq.setFirstResult(query.page() * query.size());
        tq.setMaxResults(query.size());

        List<AuditEntry> results = tq.getResultList();

        // Count
        var countCq = cb.createQuery(Long.class);
        var countRoot = countCq.from(AuditEntry.class);
        countCq.select(cb.count(countRoot));
        countCq.where(predicates.toArray(new Predicate[0]));
        long total = em.createQuery(countCq).getSingleResult();

        return PagedResult.of(results, total, query.page(), query.size());
    }

    public List<FieldChange> findFieldChangesByTableAndField(
            String tableName, String fieldName, String tenantId) {
        return em.createQuery(
                "SELECT fc FROM FieldChange fc JOIN fc.auditEntry a "
                + "WHERE a.tableName = :tableName AND fc.fieldName = :fieldName "
                + "AND a.tenantId = :tenantId ORDER BY a.changedOn DESC",
                FieldChange.class)
                .setParameter("tableName", tableName)
                .setParameter("fieldName", fieldName)
                .setParameter("tenantId", tenantId)
                .setMaxResults(200)
                .getResultList();
    }

    public PagedResult<AuditEntry> findByChangedBy(
            String changedBy, String tenantId, int page, int size) {
        var q = new AuditQuery(null, null, null, changedBy,
                null, null, null, null, "changedOn", "DESC", page, size);
        return query(q, tenantId);
    }

    public long countByTenantId(String tenantId) {
        return em.createQuery(
                "SELECT COUNT(a) FROM AuditEntry a WHERE a.tenantId = :tenantId",
                Long.class)
                .setParameter("tenantId", tenantId)
                .getSingleResult();
    }

    @Transactional
    public int deleteEntriesOlderThan(int retentionDays) {
        return em.createQuery(
                "DELETE FROM AuditEntry a WHERE a.changedOn < CURRENT_TIMESTAMP - :days")
                .setParameter("days", retentionDays + " days")
                .executeUpdate();
    }

    @Transactional
    public void deleteByTenantId(String tenantId) {
        em.createQuery("DELETE FROM AuditEntry a WHERE a.tenantId = :tenantId")
                .setParameter("tenantId", tenantId)
                .executeUpdate();
    }
}
