package com.itsm.rule.infrastructure;

import com.itsm.rule.domain.model.Rule;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RuleRepository {

    private final EntityManager em;

    public RuleRepository(EntityManager em) {
        this.em = em;
    }

    public Rule save(Rule rule) {
        em.persist(rule);
        return rule;
    }

    public Rule update(Rule rule) {
        return em.merge(rule);
    }

    public void deleteById(String id) {
        Rule rule = em.find(Rule.class, id);
        if (rule != null) em.remove(rule);
    }

    public List<Rule> findByTableNameAndTriggerTypeAndTenantId(
            String tableName, String triggerType, String tenantId) {
        return em.createQuery(
                "SELECT r FROM Rule r WHERE r.tableName = :table "
                + "AND r.triggerType = :trigger AND r.tenantId = :tenant "
                + "AND r.isActive = true ORDER BY r.executionOrder",
                Rule.class)
                .setParameter("table", tableName)
                .setParameter("trigger", triggerType)
                .setParameter("tenant", tenantId)
                .getResultList();
    }

    public List<Rule> findByTableNameAndTriggerTypeAndTenantIdIsNull(
            String tableName, String triggerType) {
        return em.createQuery(
                "SELECT r FROM Rule r WHERE r.tableName = :table "
                + "AND r.triggerType = :trigger AND r.tenantId IS NULL "
                + "AND r.isActive = true ORDER BY r.executionOrder",
                Rule.class)
                .setParameter("table", tableName)
                .setParameter("trigger", triggerType)
                .getResultList();
    }

    public List<Rule> findAllByTenantId(String tenantId) {
        return em.createQuery(
                "SELECT r FROM Rule r WHERE r.tenantId = :tenant ORDER BY r.tableName, r.executionOrder",
                Rule.class)
                .setParameter("tenant", tenantId)
                .getResultList();
    }
}
