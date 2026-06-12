package com.itsm.cmdb.domain.service;

import com.itsm.cmdb.domain.model.*;
import jakarta.persistence.EntityManager;
import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CiService {

    private static final Logger log = LoggerFactory.getLogger(CiService.class);
    private final EntityManager em;
    private final CiRelationService relationService;

    public CiService(EntityManager em, CiRelationService relationService) {
        this.em = em;
        this.relationService = relationService;
    }

    @Transactional
    public ConfigurationItem create(ConfigurationItem ci) {
        ci.setTenantId(TenantContext.getRequired());
        em.persist(ci);
        log.info("CI created: {} [type={}, tenant={}]", ci.getCiId(), ci.getType(), ci.getTenantId());
        return ci;
    }

    public Optional<ConfigurationItem> get(String ciId) {
        String tenantId = TenantContext.getRequired();
        return em.createQuery(
                "SELECT c FROM ConfigurationItem c WHERE c.ciId = :ciId AND c.tenantId = :tenant",
                ConfigurationItem.class)
                .setParameter("ciId", ciId).setParameter("tenant", tenantId)
                .getResultStream().findFirst();
    }

    public List<ConfigurationItem> listByType(String type) {
        return em.createQuery(
                "SELECT c FROM ConfigurationItem c WHERE c.type = :type AND c.tenantId = :tenant",
                ConfigurationItem.class)
                .setParameter("type", type)
                .setParameter("tenant", TenantContext.getRequired())
                .getResultList();
    }

    public List<ConfigurationItem> listAll() {
        return em.createQuery(
                "SELECT c FROM ConfigurationItem c WHERE c.tenantId = :tenant ORDER BY c.name",
                ConfigurationItem.class)
                .setParameter("tenant", TenantContext.getRequired())
                .getResultList();
    }

    @Transactional
    public void delete(String ciId) {
        String tenantId = TenantContext.getRequired();
        em.createQuery("DELETE FROM ConfigurationItem c WHERE c.ciId = :ciId AND c.tenantId = :tenant")
                .setParameter("ciId", ciId).setParameter("tenant", tenantId)
                .executeUpdate();
        relationService.removeAllRelations(ciId);
    }
}
