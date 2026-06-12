package com.itsm.dsl.ast;

import java.util.ArrayList;
import java.util.List;

/** Sealed interface for all AST nodes. */
public sealed interface AstNode
        permits AstNode.TableDefinition, AstNode.FieldDefinition,
                AstNode.WorkflowDefinition, AstNode.StateNode,
                AstNode.TransitionNode, AstNode.HumanTaskNode,
                AstNode.AutomatedTaskNode, AstNode.RuleDefinition,
                AstNode.SlaDefinition, AstNode.ScheduledJobDefinition,
                AstNode.ExternalFunctionDefinition, AstNode.PluginDefinition,
                AstNode.SecurityPolicyDefinition, AstNode.TypeDefinition,
                AstNode.TenantDefinition, AstNode.DslScript {

    /** Returns the optional tenant scope; null = platform-level. */
    default String tenantId() { return null; }

    record DslScript(List<AstNode> nodes) implements AstNode {}

    record TableDefinition(String name, String parent, List<FieldDefinition> fields,
                            String tenantId) implements AstNode {}
    record FieldDefinition(String type, String name, List<String> modifiers,
                            String defaultValue, List<String> choiceValues)
                            implements AstNode {}

    record WorkflowDefinition(String name, List<AstNode> body) implements AstNode {}
    record StateNode(String name, String type) implements AstNode {}
    record TransitionNode(String from, String to, String event) implements AstNode {}
    record HumanTaskNode(String name) implements AstNode {}
    record AutomatedTaskNode(String name) implements AstNode {}

    record RuleDefinition(String name, String table, String trigger)
            implements AstNode {}
    record SlaDefinition(String name, String table) implements AstNode {}
    record ScheduledJobDefinition(String name, String schedule, String mode)
            implements AstNode {}
    record ExternalFunctionDefinition(String name, String type) implements AstNode {}
    record PluginDefinition(String name) implements AstNode {}
    record SecurityPolicyDefinition(String name) implements AstNode {}
    record TypeDefinition(String name,
                           List<FieldDefinition> fields) implements AstNode {}

    record TenantDefinition(String name, String displayName, String locale,
                             String timezone,
                             List<AstNode> tables) implements AstNode {
        @Override public String tenantId() { return name; }
    }
}
