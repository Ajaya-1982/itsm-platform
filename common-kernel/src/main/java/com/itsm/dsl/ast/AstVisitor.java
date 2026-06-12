package com.itsm.dsl.ast;

import com.itsm.dsl.ast.AstNode.*;

/** Visitor pattern for traversing the DSL AST. */
public interface AstVisitor<R> {

    R visit(DslScript node);
    R visit(TableDefinition node);
    R visit(FieldDefinition node);
    R visit(WorkflowDefinition node);
    R visit(StateNode node);
    R visit(TransitionNode node);
    R visit(HumanTaskNode node);
    R visit(AutomatedTaskNode node);
    R visit(RuleDefinition node);
    R visit(SlaDefinition node);
    R visit(ScheduledJobDefinition node);
    R visit(ExternalFunctionDefinition node);
    R visit(PluginDefinition node);
    R visit(SecurityPolicyDefinition node);
    R visit(TypeDefinition node);
    R visit(TenantDefinition node);

    /** Default dispatch. */
    @SuppressWarnings("unchecked")
    default R visit(AstNode node) {
        return switch (node) {
            case DslScript n -> visit(n);
            case TableDefinition n -> visit(n);
            case FieldDefinition n -> visit(n);
            case WorkflowDefinition n -> visit(n);
            case StateNode n -> visit(n);
            case TransitionNode n -> visit(n);
            case HumanTaskNode n -> visit(n);
            case AutomatedTaskNode n -> visit(n);
            case RuleDefinition n -> visit(n);
            case SlaDefinition n -> visit(n);
            case ScheduledJobDefinition n -> visit(n);
            case ExternalFunctionDefinition n -> visit(n);
            case PluginDefinition n -> visit(n);
            case SecurityPolicyDefinition n -> visit(n);
            case TypeDefinition n -> visit(n);
            case TenantDefinition n -> visit(n);
        };
    }
}
