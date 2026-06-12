package com.itsm.dsl.parser;

import com.itsm.dsl.ast.AstNode;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simplified regex-based parser for when JavaCC-generated parser
 * is not yet compiled.  Handles the most common DSL constructs.
 */
public final class RegexFallbackParser {

    private static final Pattern TABLE_PAT = Pattern.compile(
            "table\\s+(\\w+)(?:\\s+extends\\s+(\\w+))?\\s*\\{([^}]*)\\}",
            Pattern.DOTALL);
    private static final Pattern TENANT_PAT = Pattern.compile(
            "tenant\\s+(\\w+)\\s*\\{([^}]*)\\}",
            Pattern.DOTALL);
    private static final Pattern WORKFLOW_PAT = Pattern.compile(
            "workflow\\s+(\\w+)\\s*\\{([^}]*)\\}",
            Pattern.DOTALL);
    private static final Pattern RULE_PAT = Pattern.compile(
            "rule\\s+(\\w+)\\s*\\{([^}]*)\\}",
            Pattern.DOTALL);
    private static final Pattern SLA_PAT = Pattern.compile(
            "sla\\s+(\\w+)\\s*\\{([^}]*)\\}",
            Pattern.DOTALL);

    public static ParseResult parse(String source) {
        List<AstNode> nodes = new ArrayList<>();

        parseTableDefs(source, nodes);
        parseTenantDefs(source, nodes);
        parseWorkflowDefs(source, nodes);
        parseRuleDefs(source, nodes);
        parseSlaDefs(source, nodes);

        if (nodes.isEmpty()) {
            return ParseResult.failure("No valid DSL constructs found");
        }
        return ParseResult.success(new AstNode.DslScript(nodes));
    }

    private static void parseTableDefs(String source, List<AstNode> nodes) {
        Matcher m = TABLE_PAT.matcher(source);
        while (m.find()) {
            String name = m.group(1);
            String parent = m.group(2);
            nodes.add(new AstNode.TableDefinition(name, parent, List.of(), null));
        }
    }

    private static void parseTenantDefs(String source, List<AstNode> nodes) {
        Matcher m = TENANT_PAT.matcher(source);
        while (m.find()) {
            String name = m.group(1);
            List<AstNode> tables = new ArrayList<>();
            parseTableDefs(m.group(2), tables);  // nested tables
            nodes.add(new AstNode.TenantDefinition(
                    name, name, "en", "UTC", tables));
        }
    }

    private static void parseWorkflowDefs(String source, List<AstNode> nodes) {
        Matcher m = WORKFLOW_PAT.matcher(source);
        while (m.find()) {
            nodes.add(new AstNode.WorkflowDefinition(m.group(1), List.of()));
        }
    }

    private static void parseRuleDefs(String source, List<AstNode> nodes) {
        Matcher m = RULE_PAT.matcher(source);
        while (m.find()) {
            nodes.add(new AstNode.RuleDefinition(m.group(1), "unknown", "BEFORE_INSERT"));
        }
    }

    private static void parseSlaDefs(String source, List<AstNode> nodes) {
        Matcher m = SLA_PAT.matcher(source);
        while (m.find()) {
            nodes.add(new AstNode.SlaDefinition(m.group(1), "unknown"));
        }
    }
}
