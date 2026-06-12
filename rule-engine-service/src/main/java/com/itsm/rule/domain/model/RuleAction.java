package com.itsm.rule.domain.model;

import java.util.Map;

/**
 * A single action within a rule. Serialised to JSON in the Rule.actions column.
 */
public record RuleAction(
        String type,          // SET_FIELD, SEND_NOTIFICATION, RUN_SCRIPT, CALL_WORKFLOW, CALL_API, THROW_ERROR, LOG
        String target,        // field name, notification template, workflow name, API URL
        String expression,    // MVEL expression or literal value
        Map<String, Object> configuration
) {
    public static final String SET_FIELD = "SET_FIELD";
    public static final String SEND_NOTIFICATION = "SEND_NOTIFICATION";
    public static final String RUN_SCRIPT = "RUN_SCRIPT";
    public static final String CALL_WORKFLOW = "CALL_WORKFLOW";
    public static final String CALL_API = "CALL_API";
    public static final String THROW_ERROR = "THROW_ERROR";
    public static final String LOG = "LOG";
}
