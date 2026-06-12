package com.itsm.rule.domain.engine;

import com.itsm.common.tenant.TenantContext;
import com.itsm.rule.domain.model.Rule;
import com.itsm.rule.infrastructure.RuleRepository;
import com.itsm.rule.infrastructure.RuleCache;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Tenant-scoped rule registry with caching.
 * <p>
 * Cache keys: {@code {tenantId}:rule:{tableName}:{triggerType}}
 * </p>
 */
@Component
public class RuleRegistry {

    private final RuleRepository ruleRepository;
    private final RuleCache cache;

    public RuleRegistry(RuleRepository ruleRepository, RuleCache cache) {
        this.ruleRepository = ruleRepository;
        this.cache = cache;
    }

    public List<Rule> getRules(String tenantId, String tableName, String triggerType) {
        String cacheKey = tenantId + ":rule:" + tableName + ":" + triggerType;
        return cache.get(cacheKey).orElseGet(() -> {
            List<Rule> rules = ruleRepository.findByTableNameAndTriggerTypeAndTenantId(
                    tableName, triggerType, tenantId);
            // Also include platform-level rules (null tenant_id)
            List<Rule> platformRules = ruleRepository
                    .findByTableNameAndTriggerTypeAndTenantIdIsNull(tableName, triggerType);
            List<Rule> all = new ArrayList<>(rules);
            all.addAll(platformRules);
            all.sort((a, b) -> Integer.compare(a.getExecutionOrder(), b.getExecutionOrder()));
            cache.put(cacheKey, all);
            return all;
        });
    }

    public void invalidate(String tenantId, String tableName) {
        for (String trigger : List.of("BEFORE_INSERT", "AFTER_INSERT",
                "BEFORE_UPDATE", "AFTER_UPDATE", "BEFORE_DELETE", "AFTER_DELETE",
                "ON_QUERY")) {
            cache.invalidate(tenantId + ":rule:" + tableName + ":" + trigger);
        }
    }
}
