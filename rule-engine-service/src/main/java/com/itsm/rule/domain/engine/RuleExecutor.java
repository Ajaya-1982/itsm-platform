package com.itsm.rule.domain.engine;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.common.tenant.TenantContext;
import com.itsm.rule.domain.model.Rule;
import com.itsm.rule.domain.model.RuleAction;
import com.itsm.rule.domain.model.RuleContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Executes rules for a given table and trigger type.
 * <p>
 * Called by the Record Service before/after each CRUD operation.
 * Rules are evaluated in executionOrder; BEFORE triggers can modify
 * the record; AFTER triggers execute side effects.
 * </p>
 */
@Service
public class RuleExecutor {

    private static final Logger log = LoggerFactory.getLogger(RuleExecutor.class);
    private final RuleRegistry registry;
    private final ConditionEvaluator conditionEvaluator;
    private final ActionEvaluator actionEvaluator;
    private final ObjectMapper mapper = new ObjectMapper();

    public RuleExecutor(RuleRegistry registry, ConditionEvaluator conditionEvaluator,
                         ActionEvaluator actionEvaluator) {
        this.registry = registry;
        this.conditionEvaluator = conditionEvaluator;
        this.actionEvaluator = actionEvaluator;
    }

    /**
     * Executes all active rules matching the table and trigger type.
     * Returns the (possibly modified) record map.
     */
    public Map<String, Object> executeRules(String tableName, String triggerType,
                                             Map<String, Object> current,
                                             Map<String, Object> previous) {
        String tenantId = TenantContext.getRequired();
        List<Rule> rules = registry.getRules(tenantId, tableName, triggerType);

        if (rules.isEmpty()) return current;

        RuleContext context = new RuleContext(tenantId, tableName, triggerType,
                new HashMap<>(current), previous, Map.of());

        for (Rule rule : rules) {
            if (!rule.isActive()) continue;

            boolean conditionMet = conditionEvaluator.evaluate(
                    rule.getConditionExpression(), context);

            if (conditionMet) {
                log.debug("Rule '{}' triggered for {}.{} ({})",
                        rule.getName(), tableName, triggerType, tenantId);
                executeActions(rule, context, current);
            }
        }

        return current;
    }

    @SuppressWarnings("unchecked")
    private void executeActions(Rule rule, RuleContext context,
                                 Map<String, Object> record) {
        if (rule.getActions() == null || rule.getActions().isBlank()) return;

        try {
            List<Map<String, Object>> actionList = mapper.readValue(
                    rule.getActions(), new TypeReference<List<Map<String, Object>>>() {});

            for (Map<String, Object> actionMap : actionList) {
                RuleAction action = new RuleAction(
                        (String) actionMap.get("type"),
                        (String) actionMap.get("target"),
                        (String) actionMap.get("expression"),
                        (Map<String, Object>) actionMap.get("configuration")
                );
                actionEvaluator.evaluate(action, context, record);
            }
        } catch (Exception e) {
            log.error("Failed to execute actions for rule '{}': {}", rule.getName(), e.getMessage());
        }
    }
}
