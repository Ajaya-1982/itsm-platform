package com.itsm.cmdb.domain.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.cmdb.domain.model.CiBaseline;
import com.itsm.cmdb.domain.model.ConfigurationItem;
import com.itsm.common.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BaselineService {

    private static final Logger log = LoggerFactory.getLogger(BaselineService.class);
    private final EntityManager em;
    private final ObjectMapper mapper = new ObjectMapper();

    public BaselineService(EntityManager em) { this.em = em; }

    @Transactional
    public CiBaseline createBaseline(String name) {
        String tenantId = TenantContext.getRequired();
        List<ConfigurationItem> allCis = em.createQuery(
                "SELECT c FROM ConfigurationItem c WHERE c.tenantId = :tenant",
                ConfigurationItem.class)
                .setParameter("tenant", tenantId).getResultList();

        CiBaseline baseline = new CiBaseline(name, toJson(allCis), tenantId);
        em.persist(baseline);
        log.info("Baseline '{}' created for tenant '{}' with {} CIs",
                name, tenantId, allCis.size());
        return baseline;
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> compareBaselines(String baseline1Id, String baseline2Id) {
        try {
            CiBaseline b1 = em.find(CiBaseline.class, baseline1Id);
            CiBaseline b2 = em.find(CiBaseline.class, baseline2Id);
            if (b1 == null || b2 == null) {
                return Map.of("error", "One or both baselines not found");
            }

            List<Map<String, Object>> cis1 = mapper.readValue(b1.getSnapshot(),
                    new TypeReference<List<Map<String, Object>>>() {});
            List<Map<String, Object>> cis2 = mapper.readValue(b2.getSnapshot(),
                    new TypeReference<List<Map<String, Object>>>() {});

            Map<String, Map<String, Object>> index1 = indexByCiId(cis1);
            Map<String, Map<String, Object>> index2 = indexByCiId(cis2);

            List<String> added = new ArrayList<>();
            List<String> removed = new ArrayList<>();
            List<Map<String, Object>> changed = new ArrayList<>();

            // Find added CIs (in b2 but not in b1)
            for (String ciId : index2.keySet()) {
                if (!index1.containsKey(ciId)) added.add(ciId);
            }
            // Find removed CIs (in b1 but not in b2)
            for (String ciId : index1.keySet()) {
                if (!index2.containsKey(ciId)) removed.add(ciId);
            }
            // Find changed CIs
            for (String ciId : index1.keySet()) {
                Map<String, Object> ci1 = index1.get(ciId);
                Map<String, Object> ci2 = index2.get(ciId);
                if (ci2 != null && !ci1.equals(ci2)) {
                    changed.add(Map.of("ciId", ciId, "name", ci1.getOrDefault("name", ciId)));
                }
            }

            return Map.of(
                    "baseline1", b1.getName(), "baseline2", b2.getName(),
                    "added", added, "addedCount", added.size(),
                    "removed", removed, "removedCount", removed.size(),
                    "changed", changed, "changedCount", changed.size()
            );
        } catch (Exception e) {
            log.error("Failed to compare baselines: {}", e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    @Transactional
    public int restoreFromBaseline(String baselineId) {
        CiBaseline baseline = em.find(CiBaseline.class, baselineId);
        if (baseline == null) return 0;
        try {
            List<Map<String, Object>> cis = mapper.readValue(baseline.getSnapshot(),
                    new TypeReference<List<Map<String, Object>>>() {});
            String tenantId = baseline.getTenantId();

            // Remove current CIs
            em.createQuery("DELETE FROM ConfigurationItem c WHERE c.tenantId = :tenant")
                    .setParameter("tenant", tenantId).executeUpdate();
            em.createQuery("DELETE FROM CiRelation r WHERE r.tenantId = :tenant")
                    .setParameter("tenant", tenantId).executeUpdate();

            // Re-create from baseline
            for (Map<String, Object> ciMap : cis) {
                ConfigurationItem ci = new ConfigurationItem(
                        (String) ciMap.get("ciId"),
                        (String) ciMap.get("name"),
                        (String) ciMap.get("type"), tenantId);
                ci.setStatus((String) ciMap.getOrDefault("status", "Operational"));
                ci.setAttributes((String) ciMap.get("attributes"));
                ci.setLocation((String) ciMap.get("location"));
                ci.setOwner((String) ciMap.get("owner"));
                ci.setService((String) ciMap.get("service"));
                em.persist(ci);
            }
            log.info("Baseline '{}' restored: {} CIs recreated for tenant '{}'",
                    baseline.getName(), cis.size(), tenantId);
            return cis.size();
        } catch (Exception e) {
            log.error("Failed to restore baseline: {}", e.getMessage());
            return 0;
        }
    }

    private String toJson(Object obj) {
        try { return mapper.writeValueAsString(obj); } catch (Exception e) { return "[]"; }
    }

    private Map<String, Map<String, Object>> indexByCiId(
            List<Map<String, Object>> cis) {
        Map<String, Map<String, Object>> index = new LinkedHashMap<>();
        for (Map<String, Object> ci : cis) {
            String ciId = (String) ci.get("ciId");
            if (ciId != null) index.put(ciId, ci);
        }
        return index;
    }
}
