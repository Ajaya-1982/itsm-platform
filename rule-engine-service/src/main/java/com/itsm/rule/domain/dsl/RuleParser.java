package com.itsm.rule.domain.dsl;

import com.itsm.common.tenant.TenantContext;
import com.itsm.rule.domain.model.Rule;
import com.itsm.rule.domain.model.RuleAction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses a DSL string into Rule objects.
 * <p>
 * Example DSL:
 * <pre>
 * rule AutoAssignPriority {
 *     table Incident
 *     trigger BEFORE_INSERT
 *     when impact == "Enterprise" && urgency == "Critical"
 *     then [
 *         SET_FIELD priority = "1 - Critical",
 *         SEND_NOTIFICATION template = "p1_incident"
 *     ]
 * }
 * </pre>
 * </p>
 */
@Component
public class RuleParser {

    private static final Logger log = LoggerFactory.getLogger(RuleParser.class);

    private static final Pattern RULE_PATTERN = Pattern.compile(
            "rule\\s+(\\w+)\\s*\\{([^}]*)\\}",
            Pattern.DOTALL);

    private static final Pattern TABLE_PATTERN = Pattern.compile(
            "table\\s+(\\w+)");
    private static final Pattern TRIGGER_PATTERN = Pattern.compile(
            "trigger\\s+(BEFORE_INSERT|AFTER_INSERT|BEFORE_UPDATE|AFTER_UPDATE|BEFORE_DELETE|AFTER_DELETE|ON_QUERY)");
    private static final Pattern WHEN_PATTERN = Pattern.compile(
            "when\\s+(.+?)\\s+then", Pattern.DOTALL);
    private static final Pattern ACTION_PATTERN = Pattern.compile(
            "(SET_FIELD|SEND_NOTIFICATION|RUN_SCRIPT|CALL_WORKFLOW|CALL_API|THROW_ERROR|LOG)\\s+(.+)",
            Pattern.MULTILINE);

    /**
     * Parses a DSL string into a list of Rule objects.
     */
    public List<Rule> parse(String dslText) {
        String tenantId = TenantContext.getOrDefault("default");
        List<Rule> rules = new ArrayList<>();

        Matcher ruleMatcher = RULE_PATTERN.matcher(dslText);
        while (ruleMatcher.find()) {
            String name = ruleMatcher.group(1);
            String body = ruleMatcher.group(2);

            Rule rule = new Rule(name, extractTable(body),
                    extractTrigger(body), tenantId);

            String condition = extractCondition(body);
            if (condition != null) rule.setConditionExpression(condition.trim());

            rule.setActions(toActionsJson(extractActions(body)));
            rules.add(rule);
        }

        log.info("Parsed {} rules from DSL", rules.size());
        return rules;
    }

    private String extractTable(String body) {
        Matcher m = TABLE_PATTERN.matcher(body);
        return m.find() ? m.group(1) : "unknown";
    }

    private String extractTrigger(String body) {
        Matcher m = TRIGGER_PATTERN.matcher(body);
        return m.find() ? m.group(1) : Rule.BEFORE_INSERT;
    }

    private String extractCondition(String body) {
        Matcher m = WHEN_PATTERN.matcher(body);
        return m.find() ? m.group(1).trim() : null;
    }

    private List<String> extractActions(String body) {
        List<String> actions = new ArrayList<>();
        Matcher m = ACTION_PATTERN.matcher(body);
        while (m.find()) {
            actions.add(m.group(1) + " " + m.group(2));
        }
        return actions;
    }

    private String toActionsJson(List<String> actions) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper()
                    .writeValueAsString(actions);
        } catch (Exception e) { return "[]"; }
    }
}
