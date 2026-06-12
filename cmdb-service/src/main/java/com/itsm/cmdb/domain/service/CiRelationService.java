package com.itsm.cmdb.domain.service;

import com.itsm.cmdb.domain.model.*;
import com.itsm.common.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CiRelationService {

    private static final Logger log = LoggerFactory.getLogger(CiRelationService.class);
    private final EntityManager em;

    public CiRelationService(EntityManager em) { this.em = em; }

    @Transactional
    public CiRelation createRelation(CiRelation relation) {
        relation.setTenantId(TenantContext.getRequired());
        em.persist(relation);
        log.info("CI relation: {} --[{}]--> {} [tenant={}]",
                relation.getSourceCiId(), relation.getRelationType(),
                relation.getTargetCiId(), relation.getTenantId());
        return relation;
    }

    public List<CiRelation> getRelations(String ciId) {
        String tenantId = TenantContext.getRequired();
        return em.createQuery(
                "SELECT r FROM CiRelation r WHERE r.tenantId = :tenant "
                + "AND (r.sourceCiId = :ciId OR r.targetCiId = :ciId)",
                CiRelation.class)
                .setParameter("tenant", tenantId).setParameter("ciId", ciId)
                .getResultList();
    }

    /** BFS graph traversal within tenant boundary */
    public DependencyPath findPath(String sourceCiId, String targetCiId) {
        String tenantId = TenantContext.getRequired();
        long start = System.currentTimeMillis();

        // BFS through relations — all scoped to tenant
        Queue<List<String>> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        queue.add(List.of(sourceCiId));
        visited.add(sourceCiId);

        while (!queue.isEmpty()) {
            List<String> path = queue.poll();
            String current = path.getLast();

            List<CiRelation> relations = em.createQuery(
                    "SELECT r FROM CiRelation r WHERE r.tenantId = :tenant "
                    + "AND r.sourceCiId = :ciId", CiRelation.class)
                    .setParameter("tenant", tenantId)
                    .setParameter("ciId", current)
                    .getResultList();

            for (CiRelation r : relations) {
                if (r.getTargetCiId().equals(targetCiId)) {
                    List<String> fullPath = new ArrayList<>(path);
                    fullPath.add(targetCiId);
                    return new DependencyPath(fullPath, List.of(r.getRelationType()),
                            fullPath.size() - 1,
                            System.currentTimeMillis() - start);
                }
                if (visited.add(r.getTargetCiId())) {
                    List<String> newPath = new ArrayList<>(path);
                    newPath.add(r.getTargetCiId());
                    queue.add(newPath);
                }
            }
        }
        return DependencyPath.empty();
    }

    /** Returns CIs that depend on the given CI (reverse lookup) */
    public List<String> findDependents(String ciId) {
        String tenantId = TenantContext.getRequired();
        return em.createQuery(
                "SELECT r.sourceCiId FROM CiRelation r WHERE r.targetCiId = :ciId "
                + "AND r.tenantId = :tenant AND r.relationType = 'DEPENDS_ON'",
                String.class)
                .setParameter("ciId", ciId).setParameter("tenant", tenantId)
                .getResultList();
    }

    /** Impact analysis: all CIs affected if this CI fails */
    public Set<String> impactAnalysis(String ciId) {
        Set<String> impacted = new LinkedHashSet<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(ciId);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            List<String> dependents = findDependents(current);
            for (String dep : dependents) {
                if (impacted.add(dep)) queue.add(dep);
            }
        }
        return impacted;
    }

    @Transactional
    public void removeAllRelations(String ciId) {
        String tenantId = TenantContext.getRequired();
        em.createQuery("DELETE FROM CiRelation r WHERE r.tenantId = :tenant "
                + "AND (r.sourceCiId = :ciId OR r.targetCiId = :ciId)")
                .setParameter("tenant", tenantId).setParameter("ciId", ciId)
                .executeUpdate();
    }
}
