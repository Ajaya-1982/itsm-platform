# ITSM Platform DSL — Complete Grammar

## Table of Contents
1. [Overview](#overview)
2. [EBNF Grammar](#ebnf-grammar)
3. [JavaCC Grammar](#javacc-grammar)
4. [Lexical Elements](#lexical-elements)
5. [Production Rules](#production-rules)
6. [Examples](#examples)

---

## Overview

The ITSM Platform DSL (Domain Specification Language) is a declarative language for defining:
- **Tables** — Dynamic data structures
- **Workflows** — State machines for process automation
- **Rules** — Business logic triggers and actions
- **SLAs** — Service level agreements
- **Scheduled Jobs** — Batch operations
- **Tenants** — Multi-tenant configurations
- **Types** — Custom data types

The DSL uses **JavaCC** for canonical parsing with a **Regex Fallback Parser** for compatibility.

---

## EBNF Grammar

### Complete EBNF Specification

```ebnf
DSLScript
    = Definition*

Definition
    = TableDefinition
    | WorkflowDefinition
    | RuleDefinition
    | SlaDefinition
    | ScheduledJobDefinition
    | TenantDefinition
    | TypeDefinition

/* ═══════════════════════════════════════════════════════════════════ */
/* TABLE DEFINITIONS                                                     */
/* ═══════════════════════════════════════════════════════════════════ */

TableDefinition
    = "table" Identifier ("extends" Identifier)?
      "{" (FieldDefinition | IndexDefinition)* "}"

FieldDefinition
    = Type Identifier FieldModifier*

Type
    = "string" | "integer" | "decimal" | "date" | "datetime" | "boolean"
    | "list<" Type ">" | "reference:" Identifier | "json"

FieldModifier
    = "required"
    | "unique"
    | "encrypted"
    | "default" DefaultValue
    | "values" "(" StringList ")"
    | "maxSize" Integer
    | "range" "(" Expression "," Expression ")"
    | "label" "{" LabelBody "}"
    | "helpText" "{" LabelBody "}"

DefaultValue
    = StringLiteral | IntegerLiteral | BooleanLiteral | "null"

LabelBody
    = (LanguageTag ":" StringLiteral)*

LanguageTag
    = "en" | "es" | "fr" | "de" | "zh" | ...

IndexDefinition
    = "index" Identifier "on" "(" IdentifierList ")"

/* ═══════════════════════════════════════════════════════════════════ */
/* WORKFLOW DEFINITIONS                                                  */
/* ═══════════════════════════════════════════════════════════════════ */

WorkflowDefinition
    = "workflow" Identifier
      "{" WorkflowElement* "}"

WorkflowElement
    = StateDefinition
    | TransitionDefinition
    | GuardDefinition
    | ActionDefinition

StateDefinition
    = "state" Identifier ("type" StateType)? StateBody?

StateType
    = "INITIAL"    /* Starting state */
    | "FINAL"      /* Terminal state */
    | "NORMAL"     /* Regular state */
    | "TASK"       /* Human task state */
    | "CHOICE"     /* Decision point */
    | "PARALLEL"   /* Parallel execution */
    | "HISTORY"    /* History state */

StateBody
    = "{" (OnEntry | OnExit | SlaRef)* "}"

OnEntry
    = "onEntry" "{" Action* "}"

OnExit
    = "onExit" "{" Action* "}"

SlaRef
    = "sla" Identifier

TransitionDefinition
    = "transition" Identifier "->" Identifier
      ("on" EventName)?
      ("guard" GuardExpression)?
      TransitionBody?

EventName
    = Identifier

GuardExpression
    = Expression

TransitionBody
    = "{" Action* "}"

Action
    = SET_FIELD
    | SEND_NOTIFICATION
    | RUN_SCRIPT
    | CALL_WORKFLOW
    | CALL_API
    | THROW_ERROR
    | LOG

SET_FIELD
    = "SET_FIELD" FieldName "=" Expression ";"

SEND_NOTIFICATION
    = "SEND_NOTIFICATION"
      "template" "=" StringLiteral
      ("channel" "=" ("EMAIL" | "SMS" | "SLACK" | "WEBHOOK"))? ";"

RUN_SCRIPT
    = "RUN_SCRIPT" "\"\"\"" ScriptContent "\"\"\"" ";"

CALL_WORKFLOW
    = "CALL_WORKFLOW" StringLiteral
      "{" ("workflowName" "=" StringLiteral | "operation" "=" StringLiteral)* "}" ";"

CALL_API
    = "CALL_API" StringLiteral
      ("{" ("method" "=" HTTP_METHOD | "body" "=" StringLiteral)* "}") ";"

THROW_ERROR
    = "THROW_ERROR" ("message" "=" StringLiteral)? ";"

LOG
    = "LOG" ("level" "=" LOG_LEVEL)? Expression ";"

HTTP_METHOD = "GET" | "POST" | "PUT" | "DELETE" | "PATCH"

LOG_LEVEL = "DEBUG" | "INFO" | "WARN" | "ERROR"

/* ═══════════════════════════════════════════════════════════════════ */
/* RULE DEFINITIONS                                                      */
/* ═══════════════════════════════════════════════════════════════════ */

RuleDefinition
    = "rule" Identifier
      "{" RuleElement+ "}"

RuleElement
    = TableSpecifier
    | TriggerSpecifier
    | ConditionClause
    | ActionClause

TableSpecifier
    = "table" Identifier ";"

TriggerSpecifier
    = "trigger" TriggerType ("," TriggerType)* ";"

TriggerType
    = "BEFORE_INSERT"
    | "AFTER_INSERT"
    | "BEFORE_UPDATE"
    | "AFTER_UPDATE"
    | "BEFORE_DELETE"
    | "AFTER_DELETE"
    | "ON_QUERY"

ConditionClause
    = "when" Expression ";"

ActionClause
    = "then" "{" RuleAction* "}"

RuleAction
    = SET_FIELD | SEND_NOTIFICATION | RUN_SCRIPT | CALL_WORKFLOW
    | CALL_API | THROW_ERROR | LOG

/* ═══════════════════════════════════════════════════════════════════ */
/* SLA DEFINITIONS                                                       */
/* ═══════════════════════════════════════════════════════════════════ */

SlaDefinition
    = "sla" Identifier
      "{" SlaElement+ "}"

SlaElement
    = "table" Identifier ";"
    | "condition" Expression ";"
    | "target" Duration ";"
    | "warning" "at" Percentage ";"
    | "breach" "{" RuleAction* "}"
    | "name" "{" LabelBody "}"

Duration
    = Integer ("hours" | "days" | "minutes" | "seconds")

Percentage
    = Integer "%"

/* ═══════════════════════════════════════════════════════════════════ */
/* SCHEDULED JOB DEFINITIONS                                             */
/* ═══════════════════════════════════════════════════════════════════ */

ScheduledJobDefinition
    = "scheduledJob" Identifier
      "{" ScheduledJobElement+ "}"

ScheduledJobElement
    = "schedule" CronExpression ";"
    | "execution" ExecutionMode ";"
    | "script" "{" ScriptContent "}"
    | "on" "failure" FailurePolicy ";"
    | "retries" Integer ";"
    | "timeout" Duration ";"

ExecutionMode
    = "sync" | "async" | "batch" | "singleton" | "fanout" | "workflow"

FailurePolicy
    = "RETRY" | "SKIP" | "ALERT" | "ROLLBACK"

CronExpression
    = StringLiteral

/* ═══════════════════════════════════════════════════════════════════ */
/* TENANT DEFINITIONS                                                    */
/* ═══════════════════════════════════════════════════════════════════ */

TenantDefinition
    = "tenant" Identifier
      "{" TenantElement+ "}"

TenantElement
    = TableDefinition
    | "locale" "=" LocaleCode ";"
    | "timezone" "=" TimezoneId ";"
    | "features" "{" FeatureFlag* "}"

LocaleCode
    = "en" | "es" | "fr" | "de" | "zh" | ...

TimezoneId
    = "UTC" | "America/New_York" | "Europe/London" | ...

FeatureFlag
    = Identifier "=" BooleanLiteral ";"

/* ═══════════════════════════════════════════════════════════════════ */
/* TYPE DEFINITIONS                                                      */
/* ═══════════════════════════════════════════════════════════════════ */

TypeDefinition
    = "type" Identifier
      "{" FieldDefinition* "}"

/* ═══════════════════════════════════════════════════════════════════ */
/* EXPRESSIONS & LITERALS                                                */
/* ═══════════════════════════════════════════════════════════════════ */

Expression
    = ConditionalExpression

ConditionalExpression
    = LogicalOrExpression
      ("?" Expression ":" Expression)?

LogicalOrExpression
    = LogicalAndExpression (("||" | "or") LogicalAndExpression)*

LogicalAndExpression
    = EqualityExpression (("&&" | "and") EqualityExpression)*

EqualityExpression
    = RelationalExpression (("==" | "!=" | "eq" | "ne") RelationalExpression)*

RelationalExpression
    = AdditiveExpression (("<" | ">" | "<=" | ">=" | "in" | "not in") AdditiveExpression)*

AdditiveExpression
    = MultiplicativeExpression (("+" | "-") MultiplicativeExpression)*

MultiplicativeExpression
    = UnaryExpression (("*" | "/" | "%") UnaryExpression)*

UnaryExpression
    = ("!" | "not" | "-")* PrimaryExpression

PrimaryExpression
    = "(" Expression ")"
    | FunctionCall
    | FieldAccess
    | Literal

FunctionCall
    = Identifier "(" ArgumentList? ")"

ArgumentList
    = Expression ("," Expression)*

FieldAccess
    = Identifier ("." Identifier)*

Literal
    = StringLiteral
    | IntegerLiteral
    | FloatingPointLiteral
    | BooleanLiteral
    | NullLiteral
    | DateLiteral

StringLiteral
    = "\"" StringCharacter* "\""

IntegerLiteral
    = ["-"] Digit+

FloatingPointLiteral
    = ["-"] Digit+ "." Digit+

BooleanLiteral
    = "true" | "false"

NullLiteral
    = "null"

DateLiteral
    = "date" "(" StringLiteral ")"

/* ═══════════════════════════════════════════════════════════════════ */
/* IDENTIFIERS                                                            */
/* ═══════════════════════════════════════════════════════════════════ */

Identifier
    = Letter (Letter | Digit | "_" | "-")*

Letter
    = "a".."z" | "A".."Z"

Digit
    = "0".."9"

StringList
    = StringLiteral ("," StringLiteral)*

IdentifierList
    = Identifier ("," Identifier)*

ScriptContent
    = /* Any content until closing """ */

```

---

## JavaCC Grammar

### ItsmDsl.jj (Full Source)

```javacc
options {
    STATIC = false;
    JDK_VERSION = "21";
}

PARSER_BEGIN(ItsmParser)
package com.itsm.dsl.parser;

import com.itsm.dsl.ast.AstNode;
import java.util.ArrayList;
import java.util.List;

public class ItsmParser {

    public static ParseResult parse(String source) {
        ItsmParser parser = new ItsmParser(new java.io.StringReader(source));
        try {
            List<AstNode> nodes = parser.DslScript();
            return ParseResult.success(new AstNode.DslScript(nodes));
        } catch (ParseException e) {
            return ParseResult.failure("Parse error: " + e.getMessage());
        } catch (TokenMgrError e) {
            return ParseResult.failure("Lexer error: " + e.getMessage());
        }
    }
}
PARSER_END(ItsmParser)

/* ── Top-level ──────────────────────────────────────────────────── */

List<AstNode> DslScript() :
{
    List<AstNode> nodes = new ArrayList<>();
    AstNode node;
}
{
    ( node = Definition() { nodes.add(node); } )* <EOF>
    { return nodes; }
}

AstNode Definition() :
{
    AstNode node;
}
{
    node = TableDefinition() { return node; }
  | node = WorkflowDefinition() { return node; }
  | node = RuleDefinition() { return node; }
  | node = SlaDefinition() { return node; }
  | node = ScheduledJobDefinition() { return node; }
  | node = TenantDefinition() { return node; }
  | node = TypeDefinition() { return node; }
}

/* ── Table ──────────────────────────────────────────────────────── */

AstNode TableDefinition() :
{
    Token nameTok, parentTok = null;
    List<AstNode.FieldDefinition> fields = new ArrayList<>();
    AstNode.FieldDefinition field;
}
{
    <TABLE> nameTok = <IDENTIFIER>
    [ <EXTENDS> parentTok = <IDENTIFIER> ]
    <LBRACE>
    ( field = FieldDef() { fields.add(field); } )*
    <RBRACE>
    {
        String parent = parentTok != null ? parentTok.image : null;
        return new AstNode.TableDefinition(nameTok.image, parent, fields, null);
    }
}

AstNode.FieldDefinition FieldDef() :
{
    Token typeTok, nameTok;
    List<String> modifiers = new ArrayList<>();
    Token defaultVal = null;
}
{
    typeTok = <IDENTIFIER> nameTok = <IDENTIFIER>
    [ <REQUIRED> { modifiers.add("required"); } ]
    [ <UNIQUE> { modifiers.add("unique"); } ]
    [ <DFLT> defaultVal = <STRING_LITERAL> ]
    [ <SEMICOLON> ]
    {
        return new AstNode.FieldDefinition(typeTok.image, nameTok.image,
            modifiers, defaultVal != null ? defaultVal.image : null, null);
    }
}

/* ── Workflow ───────────────────────────────────────────────────── */

AstNode WorkflowDefinition() :
{
    Token nameTok;
    List<AstNode> body = new ArrayList<>();
    AstNode wfNode;
}
{
    <WORKFLOW> nameTok = <IDENTIFIER> <LBRACE>
    ( wfNode = WfBody() { body.add(wfNode); } )*
    <RBRACE>
    { return new AstNode.WorkflowDefinition(nameTok.image, body); }
}

AstNode WfBody() :
{
    AstNode node;
}
{
    node = StateNode() { return node; }
  | node = TransitionNode() { return node; }
}

AstNode StateNode() :
{
    Token nameTok, typeTok = null;
}
{
    <STATE> nameTok = <IDENTIFIER>
    [ <TYPE> typeTok = <IDENTIFIER> ]
    [ <SEMICOLON> ]
    {
        String type = typeTok != null ? typeTok.image : "NORMAL";
        return new AstNode.StateNode(nameTok.image, type);
    }
}

AstNode TransitionNode() :
{
    Token fromTok, toTok, eventTok = null;
}
{
    <TRANSITION> fromTok = <IDENTIFIER> <TO> toTok = <IDENTIFIER>
    [ <ON> eventTok = <IDENTIFIER> ]
    <SEMICOLON>
    {
        String event = eventTok != null ? eventTok.image : null;
        return new AstNode.TransitionNode(fromTok.image, toTok.image, event);
    }
}

/* ── Rule ───────────────────────────────────────────────────────── */

AstNode RuleDefinition() :
{
    Token nameTok;
}
{
    <RULE> nameTok = <IDENTIFIER> <LBRACE> <RBRACE>
    { return new AstNode.RuleDefinition(nameTok.image, "unknown", "BEFORE_INSERT"); }
}

/* ── SLA ────────────────────────────────────────────────────────── */

AstNode SlaDefinition() :
{
    Token nameTok;
}
{
    <SLA> nameTok = <IDENTIFIER> <LBRACE> <RBRACE>
    { return new AstNode.SlaDefinition(nameTok.image, "unknown"); }
}

/* ── Scheduled Job ──────────────────────────────────────────────── */

AstNode ScheduledJobDefinition() :
{
    Token nameTok;
}
{
    <SCHEDULED_JOB> nameTok = <IDENTIFIER> <LBRACE> <RBRACE>
    { return new AstNode.ScheduledJobDefinition(nameTok.image, "\"0 0 * * *\"", "ASYNC"); }
}

/* ── Tenant ─────────────────────────────────────────────────────── */

AstNode TenantDefinition() :
{
    Token nameTok;
    List<AstNode> tables = new ArrayList<>();
    AstNode table;
}
{
    <TENANT> nameTok = <IDENTIFIER> <LBRACE>
    ( table = TableDefinition() { tables.add(table); } )*
    <RBRACE>
    { return new AstNode.TenantDefinition(nameTok.image, nameTok.image, "en", "UTC", tables); }
}

/* ── Type ───────────────────────────────────────────────────────── */

AstNode TypeDefinition() :
{
    Token nameTok;
    List<AstNode.FieldDefinition> fields = new ArrayList<>();
    AstNode.FieldDefinition field;
}
{
    <TYPE> nameTok = <IDENTIFIER> <LBRACE>
    ( field = FieldDef() { fields.add(field); } )*
    <RBRACE>
    { return new AstNode.TypeDefinition(nameTok.image, fields); }
}

/* ── Tokens ─────────────────────────────────────────────────────── */

TOKEN : { <TABLE: "table"> }
TOKEN : { <EXTENDS: "extends"> }
TOKEN : { <WORKFLOW: "workflow"> }
TOKEN : { <STATE: "state"> }
TOKEN : { <TRANSITION: "transition"> }
TOKEN : { <RULE: "rule"> }
TOKEN : { <SLA: "sla"> }
TOKEN : { <SCHEDULED_JOB: "scheduledJob"> }
TOKEN : { <TENANT: "tenant"> }
TOKEN : { <TYPE: "type"> }
TOKEN : { <REQUIRED: "required"> }
TOKEN : { <UNIQUE: "unique"> }
TOKEN : { <DFLT: "default"> }
TOKEN : { <TO: "->"> }
TOKEN : { <ON: "on"> }
TOKEN : { <LBRACE: "{"> }
TOKEN : { <RBRACE: "}"> }
TOKEN : { <SEMICOLON: ";"> }

TOKEN : {
    <IDENTIFIER: (["a"-"z","A"-"Z"]) (["a"-"z","A"-"Z","0"-"9","_","-"])* >
}

TOKEN : {
    <STRING_LITERAL: "\"" (~["\""])* "\"">
}

/* ── Whitespace and comments ────────────────────────────────────── */

SKIP : { " " | "\t" | "\n" | "\r" | "\r\n" }

SKIP : { <SINGLE_LINE_COMMENT: "//" (~["\n","\r"])* ("\n" | "\r" | "\r\n")? > }
SKIP : { <MULTI_LINE_COMMENT: "/*" (~["*"])* "*" ("*" | (~["*","/"] (~["*"])* "*"))* "/" > }

```

---

## Lexical Elements

### Reserved Keywords

| Keyword | Purpose |
|---------|---------|
| `table` | Define a data table |
| `extends` | Inherit from parent table |
| `workflow` | Define a state machine |
| `state` | Define a state in workflow |
| `transition` | Define state transition |
| `rule` | Define a business rule |
| `sla` | Define service level agreement |
| `scheduledJob` | Define scheduled job |
| `tenant` | Create tenant scope |
| `type` | Define custom type |
| `required` | Field must have value |
| `unique` | Field value must be unique |
| `default` | Default field value |
| `on` | Event specification |

### Operators

| Operator | Type | Precedence |
|----------|------|-----------|
| `||`, `or` | Logical OR | 1 (lowest) |
| `&&`, `and` | Logical AND | 2 |
| `==`, `!=`, `eq`, `ne` | Equality | 3 |
| `<`, `>`, `<=`, `>=`, `in`, `not in` | Relational | 4 |
| `+`, `-` | Additive | 5 |
| `*`, `/`, `%` | Multiplicative | 6 |
| `!`, `not`, `-` | Unary | 7 (highest) |

### Literal Types

| Type | Example | Description |
|------|---------|-------------|
| String | `"Hello World"` | Double-quoted strings |
| Integer | `42`, `-100` | Whole numbers |
| Float | `3.14`, `-2.5` | Decimal numbers |
| Boolean | `true`, `false` | Boolean values |
| Null | `null` | Null value |
| Date | `date("2025-01-15")` | ISO 8601 dates |

### Identifiers

```
Pattern: [a-zA-Z][a-zA-Z0-9_-]*
Examples:
  - Customer
  - change_request
  - approval-rule-1
  - _internalField
```

---

## Production Rules

### Extended Grammar for Full DSL

```ebnf
/* Full External Function Definition */
ExternalFunctionDefinition
    = "externalFunction" Identifier
      "{" ExternalFunctionElement+ "}"

ExternalFunctionElement
    = "type" ExternalType ";"
    | "config" "{" ConfigEntry* "}"
    | FunctionDef

ExternalType
    = "REST" | "gRPC" | "SOAP" | "GraphQL" | "AWS_LAMBDA" | "WEBHOOK"

FunctionDef
    = "function" Identifier
      "{" ("method" HttpMethod | "path" StringLiteral | "body" "{" JsonBody "}")* "}"

/* Security Policy Definition */
SecurityPolicyDefinition
    = "security" Identifier
      "{" ("allow" | "deny") Operation "where" Expression ";" "}"

Operation
    = "read" | "write" | "delete" | "execute"

/* Plugin Definition */
PluginDefinition
    = "plugin" Identifier
      "{" PluginElement* "}"

PluginElement
    = "version" StringLiteral ";"
    | "implements" StringLiteral ";"
    | "config" "{" ConfigEntry* "}"

/* Config Entries */
ConfigEntry
    = Identifier StringLiteral ";"
    | Identifier "{" ConfigEntry* "}"

JsonBody
    = /* JSON structure */
```

---

## Examples

### Complete DSL File Example

```dsl
// ─────────────────────────────────────────────────────────────────
// Tables
// ─────────────────────────────────────────────────────────────────

table Change {
    string changeNumber required unique;
    string title required;
    string description;
    string type required values ("Normal", "Standard", "Emergency");
    string status required default "Draft";
    reference assignedTo -> User;
    date createdDate required;
}

table ChangeTask {
    reference changeId -> Change required;
    string title required;
    string assignedGroup required;
    string status default "Open";
}

// ─────────────────────────────────────────────────────────────────
// Workflow Definition
// ─────────────────────────────────────────────────────────────────

workflow ChangeApproval {
    
    state Draft type INITIAL {
        onEntry {
            SET_FIELD status = "Draft";
        }
    }
    
    state PendingReview type NORMAL {
        sla approval_sla;
    }
    
    state CABReview type TASK {
        onEntry {
            SET_FIELD status = "CAB Review Pending";
            SEND_NOTIFICATION template = "cab_review_needed";
        }
    }
    
    state Approved type NORMAL;
    
    state Deployed type FINAL {
        onEntry {
            SEND_NOTIFICATION template = "change_deployed";
        }
    }
    
    transition Draft -> PendingReview on Submit;
    
    transition PendingReview -> CABReview on Forward
        guard status == "Draft";
    
    transition CABReview -> Approved on CABApprove
        guard type == "Normal" || type == "Standard";
    
    transition Approved -> Deployed on Deploy;
}

// ─────────────────────────────────────────────────────────────────
// Rules
// ─────────────────────────────────────────────────────────────────

rule AutoAssignChangeNumber {
    table Change;
    trigger BEFORE_INSERT;
    when true;
    then {
        SET_FIELD changeNumber = "CHG-" + date("now").year + "-" + uuid();
    }
}

rule NotifyEmergencyChange {
    table Change;
    trigger BEFORE_INSERT;
    when type == "Emergency";
    then {
        SEND_NOTIFICATION template = "emergency_change_alert";
        CALL_API "https://api.pagerduty.com/incidents" {
            method = "POST";
            body = "{ severity: 'critical' }";
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// SLA
// ─────────────────────────────────────────────────────────────────

sla approval_sla {
    table Change;
    condition type == "Emergency";
    target 4 hours;
    warning at 75%;
    breach {
        SEND_NOTIFICATION template = "sla_breached";
        CALL_API "https://hooks.slack.com/..." {
            method = "POST";
            body = "{ text: 'SLA breached!' }";
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// Scheduled Job
// ─────────────────────────────────────────────────────────────────

scheduledJob DailyChangeReport {
    schedule "0 9 * * *";
    execution batch;
    timeout 1 hours;
    script {
        SELECT * FROM Change WHERE createdDate >= date("today");
        NOTIFY admin_group with template="daily_report";
    }
    on failure RETRY;
}

// ─────────────────────────────────────────────────────────────────
// External API
// ─────────────────────────────────────────────────────────────────

externalFunction callJiraApi {
    type REST;
    config {
        baseUrl "https://jira.company.com/rest/api/2";
        auth {
            type BASIC;
            credentials from vault "jira-credentials";
        }
    }
    function createIssue {
        method POST;
        path "/issue";
        body {
            fields {
                project { key "${projectKey}"; }
                summary "${summary}";
                description "${description}";
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────
// Tenant Configuration
// ─────────────────────────────────────────────────────────────────

tenant acme_corp {
    locale = "en";
    timezone = "America/New_York";
    
    table CompanyConfig {
        string companyName;
        string approverGroup;
        integer emergencyThreshold default 8;
    }
}
```

---

## Grammar Notes

1. **Whitespace Handling**: Whitespace is skipped except within string literals
2. **Comments**: Both `//` single-line and `/* */` multi-line comments supported
3. **Case Sensitivity**: Keywords are case-sensitive (lowercase)
4. **Escaping**: No escape sequences in strings (use raw strings)
5. **Parsing Strategy**:
   - JavaCC parser for strict validation (primary)
   - Regex fallback parser for compatibility (secondary)

---

## File Saved

✅ **Complete DSL Grammar saved to**: `/home/ajaya/itilv4/DSL_COMPLETE_GRAMMAR.md`

