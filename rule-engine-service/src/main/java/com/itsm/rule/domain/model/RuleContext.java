package com.itsm.rule.domain.model;

import java.util.Map;

/**
 * Evaluation context passed to rule conditions and actions.
 * <p>
 * Contains the current record, previous values (for updates),
 * the trigger type, tenant, and session info.
 * </p>
 */
public record RuleContext(
        String tenantId,
        String tableName,
        String triggerType,
        Map<String, Object> current,
        Map<String, Object> previous,
        Map<String, Object> session
) {
    public static RuleContext forInsert(String tenantId, String tableName,
                                         Map<String, Object> record) {
        return new RuleContext(tenantId, tableName, Rule.BEFORE_INSERT,
                record, Map.of(), Map.of());
    }

    public static RuleContext forUpdate(String tenantId, String tableName,
                                         Map<String, Object> current,
                                         Map<String, Object> previous) {
        return new RuleContext(tenantId, tableName, Rule.BEFORE_UPDATE,
                current, previous, Map.of());
    }

    public Object getField(String fieldName) {
        return current.getOrDefault(fieldName, previous.get(fieldName));
    }
}
