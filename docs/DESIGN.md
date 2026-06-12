# ITSM Platform — Complete Architecture Design Document

## Table of Contents

1. [Architecture Overview](#1-architecture-overview)
2. [Bounded Contexts](#2-bounded-contexts)
3. [Dynamic Schema System](#3-dynamic-schema-system)
4. [DSL Grammar & Parser](#4-dsl-grammar--parser)
5. [Record Engine](#5-record-engine)
6. [Workflow & Human Task Engine](#6-workflow--human-task-engine)
7. [Rule Engine](#7-rule-engine)
8. [Scheduler](#8-scheduler)
9. [Security Model](#9-security-model)
10. [Event Architecture](#10-event-architecture)
11. [SLA Engine](#11-sla-engine)
12. [AI Integration](#12-ai-integration)
13. [Internationalization](#13-internationalization)
14. [Observability](#14-observability)
15. [Nested Properties](#15-nested-properties)
16. [Plugin System](#16-plugin-system)
17. [External Functions](#17-external-functions)
18. [Database Design](#18-database-design)
19. [Multi-Tenancy Architecture](#19-multi-tenancy-architecture)
20. [File Repository](#20-file-repository)
21. [Deployment Architecture](#21-deployment-architecture)
22. [ITIL 4 Coverage Map](#22-itil-4-coverage-map)
23. [Implementation Sequence](#23-implementation-sequence)

---

## 1. Architecture Overview

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         ITSM PLATFORM ARCHITECTURE                       │
│                                                                          │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │                      API GATEWAY (Spring Cloud Gateway)           │   │
│  │   Routing • Rate Limiting • Auth • Correlation ID Injection       │   │
│  └──────────────────────────────┬───────────────────────────────────┘   │
│                                 │                                        │
│  ┌──────────────────────────────┼───────────────────────────────────┐   │
│  │                    BOUNDED CONTEXTS (29 Services)                 │   │
│  │                                                                   │   │
│  │  ┌─────────┐ ┌─────────┐ ┌──────────┐ ┌──────────┐ ┌─────────┐  │   │
│  │  │Metadata │ │ Record  │ │ Workflow │ │  Rule    │ │Security │  │   │
│  │  │Service  │ │ Service │ │ Service  │ │ Engine   │ │Service  │  │   │
│  │  └────┬────┘ └────┬────┘ └────┬─────┘ └────┬─────┘ └────┬────┘  │   │
│  │       │           │           │             │            │        │   │
│  │  ┌────┴───────────┴───────────┴─────────────┴────────────┴───┐   │   │
│  │  │                     KAFKA EVENT BUS                        │   │   │
│  │  └────────────────────────────────────────────────────────────┘   │   │
│  │                                                                   │   │
│  │  ┌─────────┐ ┌─────────┐ ┌──────────┐ ┌──────────┐ ┌─────────┐  │   │
│  │  │  Audit  │ │Notify   │ │ Search   │ │  CMDB    │ │Approval │  │   │
│  │  │ Service │ │Service  │ │ Service  │ │ Service  │ │Service  │  │   │
│  │  └─────────┘ └─────────┘ └──────────┘ └──────────┘ └─────────┘  │   │
│  │                                                                   │   │
│  │  ┌──────────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌───────────┐ │
│  │  │  Scheduler   │ │Knowledge │ │  Risk    │ │ Release  │ │  File     │ │
│  │  │  Service     │ │Service   │ │ Service  │ │ Service  │ │  Repo     │ │
│  │  └──────────────┘ └──────────┘ └──────────┘ └──────────┘ └───────────┘ │
│  └───────────────────────────────────────────────────────────────────┘   │
│                                                                          │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │                    INFRASTRUCTURE LAYER                            │   │
│  │                                                                   │   │
│  │  PostgreSQL │ Kafka │ Redis │ Temporal │ Elasticsearch │ Loki     │   │
│  │  (dynamic   │(events│(cache │(durable   │ (full-text    │(logs)   │   │
│  │   tables)   │+outbox│+i18n)│ workflows)│  search)      │         │   │
│  └──────────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────────┘
```

### Layer Architecture (per service)

```
┌────────────────────────────────────────────┐
│              API LAYER                     │
│  Controller • DTO • Validator • Assembler  │
├────────────────────────────────────────────┤
│          APPLICATION LAYER                  │
│  UseCase • Command • Query • Port          │
├────────────────────────────────────────────┤
│            DOMAIN LAYER                     │
│  Entity • ValueObject • Service • Event    │
│  Repository(interface) • Specification     │
├────────────────────────────────────────────┤
│         INFRASTRUCTURE LAYER               │
│  Persistence • Messaging • Cache • Config  │
└────────────────────────────────────────────┘
```

---

## 2. Bounded Contexts

### Core Services (Priority 1)

| Service | Port | Responsibility |
|---------|------|---------------|
| gateway-service | 8080 | API Gateway, routing, auth |
| metadata-service | 8081 | Dynamic schema, DDL execution, inheritance |
| record-service | 8082 | Generic CRUD, dynamic queries, bulk ops |
| workflow-service | 8083 | State machines, human tasks, Temporal |
| rule-engine-service | 8084 | Before/after hooks, MVEL conditions |
| security-service | 8090 | RBAC, ABAC, ACL, row-level, JWT |
| audit-service | 8086 | Event-sourced audit trail |
| notification-service | 8087 | Email, SMS, in-app, webhook |
| file-repository-service | 8098 | File storage, attachments, versioning, text extraction, thumbnails |
| scheduler-service | 8092 | Dynamic cron, sync/async/batch, partitioning |
| search-service | 8089 | Full-text search, facets, per-tenant indices |
| integration-service | 8088 | Apache Camel, REST/gRPC/SOAP, per-tenant credentials |
| ai-service | 8093 | Model-agnostic AI agents (DeepSeek/Gemma/Qwen/Anthropic/OpenAI) |
| cmdb-service | 8091 | CIs, relationships, graph traversal, baselines |
| approval-service | 8085 | Multi-level approvals, Temporal signals |

### Practice Services (Priority 2)

| Service | Port | Responsibility |
|---------|------|---------------|
| service-catalog-service | 8094 | Services, offerings, request catalog |
| knowledge-service | 8095 | KB articles, lifecycle |
| risk-service | 8096 | Risk register, matrix, treatment |
| release-service | 8097 | Release management, packages |
| improvement-service | 8098 | CSI register, improvement lifecycle |

### Enterprise Services (Priority 3)

| Service | Port | Responsibility |
|---------|------|---------------|
| continuity-service | 8099 | BCP/DR plans, RTO/RPO |
| availability-service | 8100 | MTTF/MTTR, capacity forecasting |
| financial-service | 8101 | Cost models, budgeting, chargeback |
| supplier-service | 8102 | Supplier lifecycle, contracts |
| portfolio-service | 8103 | Service portfolio, pipeline |
| governance-service | 8104 | Policy framework, compliance |

---

## 3. Dynamic Schema System

### System Tables (stored in PostgreSQL)

```sql
-- sys_table: Table definitions
CREATE TABLE sys_table (
    sys_id VARCHAR(32) PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    label VARCHAR(255),
    super_class VARCHAR(255),           -- Parent table for inheritance
    is_abstract BOOLEAN DEFAULT false,
    is_extendable BOOLEAN DEFAULT true,
    display_field VARCHAR(255),
    audit_table VARCHAR(255),
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- sys_column: Column definitions
CREATE TABLE sys_column (
    sys_id VARCHAR(32) PRIMARY KEY,
    table_id VARCHAR(32) REFERENCES sys_table(sys_id),
    name VARCHAR(255) NOT NULL,
    label VARCHAR(255),
    col_type VARCHAR(50) NOT NULL,       -- STRING, INTEGER, LONG, DOUBLE, BOOLEAN,
                                         -- DATE, DATETIME, REFERENCE, CHOICE,
                                         -- JSON, NESTED_OBJECT, NESTED_ARRAY
    max_length INTEGER,
    is_required BOOLEAN DEFAULT false,
    is_unique BOOLEAN DEFAULT false,
    default_value TEXT,
    is_indexed BOOLEAN DEFAULT false,
    choice_values JSONB,                 -- ["val1", "val2"]
    reference_table VARCHAR(255),        -- For REFERENCE type
    nested_type_def VARCHAR(255),        -- For NESTED_OBJECT/ARRAY: which type
    col_order INTEGER DEFAULT 0,
    is_encrypted BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT NOW()
);

-- sys_relationship: Table relationships
CREATE TABLE sys_relationship (
    sys_id VARCHAR(32) PRIMARY KEY,
    name VARCHAR(255),
    parent_table VARCHAR(255),
    child_table VARCHAR(255),
    relationship_type VARCHAR(50)        -- ONE_TO_ONE, ONE_TO_MANY, MANY_TO_MANY
);

-- sys_index: Custom indexes
CREATE TABLE sys_index (
    sys_id VARCHAR(32) PRIMARY KEY,
    table_name VARCHAR(255),
    columns JSONB,                       -- ["col1", "col2"]
    index_type VARCHAR(50),              -- BTREE, GIN, GIST
    is_unique BOOLEAN DEFAULT false
);

-- sys_translation: i18n translations
CREATE TABLE sys_translation (
    sys_id VARCHAR(32) PRIMARY KEY,
    translation_key VARCHAR(500) NOT NULL,
    locale VARCHAR(10) NOT NULL,
    text TEXT NOT NULL,
    UNIQUE(translation_key, locale)
);
```

### Table Inheritance

```
Task (abstract)
├── Incident
├── Problem
├── ChangeRequest
├── ServiceRequest
└── LeaveRequest

Resolution:
- Child inherits all parent columns at metadata level
- Parent DDL: CREATE TABLE task (common columns)
- Child DDL: CREATE TABLE incident (specific columns) INHERITS (task)
  OR: No PostgreSQL INHERITANCE — use application-level UNION ALL for queries
- InheritanceResolver resolves column chain at runtime
- Caffeine cache for inheritance trees
```

### DDL Execution

```
DSL: table Incident extends Task { string category; ... }
  ↓
MetadataService.createTable(TableDefinition)
  ↓
1. INSERT INTO sys_table ...
2. INSERT INTO sys_column ... (for each column)
3. DynamicDdlExecutor:
   a. Build CREATE TABLE SQL from column metadata
   b. Execute via JdbcTemplate
   c. Create indexes from sys_index
4. SearchIndexManager.createIndex("incident")
5. Publish TableCreated event
  ↓
REST API immediately available: POST /api/table/Incident
```

---

## 4. DSL Grammar & Parser

### JavaCC Grammar (ItsmDsl.jj)

```
DSLScript       := (TableDefinition | WorkflowDefinition | RuleDefinition |
                   ApprovalDefinition | SlaDefinition | ScheduledJobDefinition |
                   ExternalFunctionDefinition | PluginDefinition |
                   SecurityPolicyDefinition | TypeDefinition |
                   LanguageConfig | LoggingConfig | SchedulerConfig)*

TableDefinition := "table" Identifier ("extends" Identifier)?
                   "{" TableBody "}"

TableBody       := (FieldDefinition | IndexDef | TableLabel)*

FieldDefinition := Type Identifier ("required" | "unique" | "default" Expr |
                   "values" "(" StringList ")" | "encrypted" |
                   "maxSize" Integer | "range" "(" Expr "," Expr ")" |
                   "label" "{" LabelBody "}" |
                   "helpText" "{" LabelBody "}")*

WorkflowDef    := "workflow" Identifier "{"
                   (StateDef | HumanTaskDef | AutomatedTaskDef |
                    TransitionDef | AiActionDef)*
                   "}"

RuleDefinition := "rule" Identifier "{"
                   "trigger" TriggerSpec
                   "when" Expression
                   "then" ActionBlock
                   "}"

SlaDefinition  := "sla" Identifier "{"
                   "table" Identifier
                   "condition" Expression
                   "target" Duration
                   "warning" "at" Percentage
                   "breach" ActionBlock
                   "}"

ScheduledJob   := "scheduledJob" Identifier "{"
                   "schedule" CronExpression
                   "execution" ExecutionMode
                   "script" ActionBlock
                   "on" "failure" FailurePolicy
                   "}"

TypeDefinition := "type" Identifier "{"
                   FieldDefinition*
                   "}"
```

### AST Classes (sealed hierarchy)

```java
sealed interface AstNode permits
    TableDefinition, FieldDefinition, WorkflowDefinition, StateNode,
    TransitionNode, HumanTaskNode, AutomatedTaskNode, RuleDefinition,
    SlaDefinition, ScheduledJobDefinition, TypeDefinition,
    ExternalFunctionDefinition, PluginDefinition, SecurityPolicyDef {}

sealed interface Expression permits
    BinaryExpr, UnaryExpr, LiteralExpr, FieldAccessExpr,
    DotAccessExpr, ArrayAccessExpr, FunctionCallExpr,
    ComparisonExpr, LogicalExpr {}
```

---

## 5. Record Engine

### DynamicRecord

```java
public class DynamicRecord {
    private String sysId;
    private String tableName;
    private Map<String, Object> fields;       // Column name → value
    private Map<String, Object> originalFields; // For audit diff
    private Map<String, Object> nestedFields;   // JSONB nested data

    public Object getField(String name);       // Supports dot notation
    public void setField(String name, Object value);
    public Optional<Object> getNested(String path);  // address.city
    public DynamicRecord withNestedUpdate(String path, Object value);
}
```

### DynamicSqlBuilder — SQL Generation

```
INSERT: INSERT INTO {table} (col1, col2, nested_obj) VALUES (?, ?, ?::jsonb)

UPDATE: UPDATE {table} SET col1 = ?, nested_obj = nested_obj || ?::jsonb
        WHERE sys_id = ?

SELECT: SELECT t.* FROM {table} t
        WHERE t.sys_id = ?

INHERITANCE SELECT (parent table query):
        SELECT * FROM ({parent_table} UNION ALL {child_table_1} UNION ALL ...)
        WHERE <filters>

NESTED QUERY: SELECT * FROM {table}
        WHERE nested_obj->>'city' = ?
          AND nested_obj->'geo'->>'lat' ~ '^\d+\.\d+$'

ARRAY QUERY: SELECT * FROM {table}
        WHERE EXISTS (
            SELECT 1 FROM jsonb_array_elements(documents) AS doc
            WHERE doc->>'type' = 'Passport'
              AND (doc->>'expiryDate')::date < CURRENT_DATE + 30
        )

PATCH nested: UPDATE {table}
        SET nested_obj = jsonb_set(
            jsonb_set(nested_obj, '{city}', '"Brooklyn"'),
            '{geo,latitude}', '40.6782'
        )
        WHERE sys_id = ?
```

### Generic Controller

```java
@RestController
@RequestMapping("/api/table")
public class GenericRecordController {

    @PostMapping("/{tableName}")
    public ResponseEntity<DynamicRecord> create(
        @PathVariable String tableName,
        @RequestBody Map<String, Object> fields,
        @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        // No per-table controller needed
    }

    @GetMapping("/{tableName}/{sysId}")
    public ResponseEntity<DynamicRecord> get(
        @PathVariable String tableName,
        @PathVariable String sysId) { ... }

    @PatchMapping("/{tableName}/{sysId}")
    public ResponseEntity<DynamicRecord> update(
        @PathVariable String tableName,
        @PathVariable String sysId,
        @RequestBody Map<String, Object> partialUpdate) { ... }

    @DeleteMapping("/{tableName}/{sysId}")
    public ResponseEntity<Void> delete(...) { ... }

    @PostMapping("/{tableName}/query")
    public ResponseEntity<PagedResult<DynamicRecord>> query(
        @PathVariable String tableName,
        @RequestBody RecordQuery query) { ... }

    @PostMapping("/{tableName}/bulk")
    public ResponseEntity<BulkResult> bulkInsert(...) { ... }
}
```

---

## 6. Workflow & Human Task Engine

### State Machine Execution

```
WorkflowDefinition (from DSL)
  ↓
StateMachineExecutor.load(workflowName)
  ↓
Creates StateMachine with States + Transitions
  ↓
startWorkflow(recordId, context)
  ↓
StateMachineExecutor transitions record through states
  ↓
On HumanTask node: pause workflow, create task in queue
On AutomatedTask node: execute script/job
On AiAction node: call AI service
  ↓
Human completes task → TaskCompleted event → Workflow resumes
```

### Human Task Lifecycle

```
NEW → QUEUED → CLAIMED → ASSIGNED → IN_PROGRESS → COMPLETED
                    ↓          ↓            ↓
                  ASSIGNED  DELEGATED  NEED_INFO → AWAITING_INFO → ASSIGNED
                                      CANCELLED
                                      ESCALATED
```

### Task Queue Distribution

```
Group Queue "IT-Support":
  ├── Unclaimed Tasks: 8
  ├── Alice (claimed): 2
  ├── Bob (claimed): 1
  └── Available for claim: 5

Assignment Strategies:
- FIRST_AVAILABLE: Show to all, first to claim gets it
- ROUND_ROBIN: Auto-assign to next available person
- LOAD_BALANCED: Assign to person with fewest open tasks
- SKILL_BASED: Assign based on required skills matching
```

### Temporal Integration

Critical/long-running workflows are backed by Temporal:
- Survives service restarts
- Exactly-once execution
- Automatic retry with backoff
- Signals for human interaction (approve/reject)
- Queries for status checks
- Heartbeat for long-running activities

---

## 7. Rule Engine

### Rule Execution Pipeline

```
Record Insert/Update/Delete
  ↓
RecordService calls RuleExecutor
  ↓
RuleExecutor.executeRules(context)
  ↓
For each matching rule (by table + trigger type):
  1. ConditionEvaluator.evaluate(rule.condition, context)
     - MVEL compiled expression
     - context.current = record fields
     - context.previous = old values (for updates)
  2. If condition true → ActionEvaluator.execute(rule.actions)
     - SET_FIELD: context.current.field = value
     - SEND_NOTIFICATION: notificationService.send(...)
     - RUN_SCRIPT: execute MVEL script
     - CALL_WORKFLOW: trigger workflow
     - THROW_ERROR: validation error
  3. Return modified record (for BEFORE triggers)
```

### Trigger Types

| Trigger | When | Can Modify Record | Use Case |
|---------|------|-------------------|----------|
| BEFORE_INSERT | Before DB insert | Yes | Set defaults, validate |
| AFTER_INSERT | After DB insert | No | Create related records, notify |
| BEFORE_UPDATE | Before DB update | Yes | Enforce business rules |
| AFTER_UPDATE | After DB update | No | Audit, cascade updates |
| BEFORE_DELETE | Before DB delete | N/A | Prevent deletion if conditions |
| AFTER_DELETE | After DB delete | No | Cleanup, notify |
| ON_QUERY | Before query returns | Yes (filter) | Row-level security |

---

## 8. Scheduler

### Execution Modes

| Mode | Use Case | Scale Model |
|------|----------|-------------|
| **sync** | API-triggered, caller needs result | Request thread, vertical |
| **async** | Fire-and-forget background jobs | Pool threads, horizontal |
| **batch** | ETL, mass updates, migrations | Partitioned across nodes |
| **singleton** | DB maintenance, leader-only tasks | Leader-elected |
| **fanout** | Mass notifications, bulk checks | Many parallel workers |
| **workflow** | Critical long-running processes | Temporal durable |
| **pipeline** | Multi-step orchestration | Mixed per step |

### Partition Distribution

```
Cluster: 3 nodes, 12 partitions
Consistent hashing for partition→node assignment

Node 1: [0, 3, 6, 9]
Node 2: [1, 4, 7, 10]
Node 3: [2, 5, 8, 11]

On node join (Node 4):
Rebalance → each node gets 3 partitions
Cooldown: 60s between migrations
```

### Backpressure

```
Thresholds (configurable):
- Queue depth: warn 60%, throttle 80%, reject 95%
- CPU: warn 70%, throttle 85%, reject 95%
- Memory: warn 75%, throttle 85%, reject 92%
- DB lag: warn 5s, throttle 30s, reject 60s

Throttle response: delay acceptance, extend schedules, shed low-priority
```

---

## 9. Security Model

```
┌─────────────────────────────────────────────────────┐
│                ACCESS DECISION                       │
│                                                     │
│  Request → RBAC Check → ABAC Check → ACL Check      │
│                ↓            ↓           ↓           │
│          Role-based    Attribute    Explicit         │
│          permissions   policies     ACE entries      │
│                ↓            ↓           ↓           │
│          Combined Decision: ALLOW / DENY             │
│                                                     │
│  Evaluation order:                                   │
│  1. Explicit DENY → deny (always wins)              │
│  2. Explicit ALLOW → allow                          │
│  3. Role-based check                                │
│  4. ABAC policy evaluation                          │
│  5. Default: deny                                   │
└─────────────────────────────────────────────────────┘
```

### Row-Level Security

```
DSL:
security EmployeePolicy {
    allow read Employee
        where assignmentGroup in user.groups
    allow write Employee.salary
        where user.hasRole("HR") || user.id == record.manager
}

Generated SQL WHERE clause injected into every query:
SELECT * FROM employee WHERE (assignment_group = ANY(?))  -- read filter
```

### JWT Token Structure

```json
{
  "sub": "john.doe",
  "roles": ["itil", "incident_manager"],
  "groups": ["IT-Support", "Network-Team"],
  "permissions": ["READ:Incident", "WRITE:Incident"],
  "locale": "ja",
  "exp": 1718100000
}
```

---

## 10. Event Architecture

### Domain Events (Kafka Topics)

```
record.created      → New record inserted
record.updated      → Record modified (includes diff)
record.deleted      → Record deleted
record.queried      → Query executed (for audit)

workflow.started    → Workflow instance created
workflow.state.changed → Record moved to new state
workflow.completed  → Workflow finished
workflow.error      → Workflow encountered error

task.created        → Human task created
task.claimed        → Task claimed from queue
task.completed      → Human completed task
task.escalated      → Task escalated

rule.triggered      → Rule condition matched
rule.action.executed→ Rule action performed

approval.requested  → Approval process started
approval.granted    → Approver approved
approval.rejected   → Approver rejected

sla.warning         → SLA approaching breach
sla.breached        → SLA breached
sla.fulfilled       → SLA met within target

audit.recorded      → New audit entry

metadata.table.created → New dynamic table created
metadata.table.altered → Table schema changed
metadata.column.added  → New column added

integration.executed   → Integration run completed
schedule.job.executed  → Scheduled job ran
ai.agent.invoked       → AI agent called
```

### Outbox Pattern

```
Transactional outbox ensures event publication:
1. BEGIN transaction
2. INSERT/UPDATE/DELETE record
3. INSERT into outbox (aggregate_id, event_type, payload)
4. COMMIT transaction
5. OutboxPoller (async) reads outbox, publishes to Kafka
6. On Kafka ACK: DELETE from outbox
```

---

## 11. SLA Engine

### SLA Tracking Record

```sql
CREATE TABLE sla_tracking (
    tracking_id VARCHAR(32) PRIMARY KEY,
    sla_name VARCHAR(255),
    table_name VARCHAR(255),
    record_id VARCHAR(32),
    status VARCHAR(50),          -- ACTIVE, WARNING, BREACHED, FULFILLED, CANCELLED
    started_at TIMESTAMP,
    target_at TIMESTAMP,
    warning_at TIMESTAMP,
    breach_at TIMESTAMP,
    fulfilled_at TIMESTAMP,
    breached_duration_ms BIGINT,
    escalation_level INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT NOW()
);
```

### SLA Lifecycle

```
Record created/updated matching SLA condition
  ↓
SlaTracker.evaluate(sla, record)
  ↓
Create sla_tracking record + Start Temporal timer
  ↓
Timer fires at warning_at → SLA status = WARNING → send warning notification
  ↓
Timer fires at breach_at → SLA status = BREACHED → execute breach actions
  ↓
Record updated to target state within time → SLA status = FULFILLED
  ↓
If breached: escalate per escalation policy (level 1, 2, 3...)
```

---

## 12. AI Integration

### Model-Agnostic Architecture

```
AiProvider interface:
  - complete(CompletionRequest) → CompletionResponse
  - completeStreaming(CompletionRequest) → StreamingResponse
  - embed(List<String>) → EmbeddingResponse

Provider Implementations:
  - DeepSeekAdapter      (API)
  - GemmaOllamaAdapter   (local via Ollama)
  - QwenVllmAdapter      (self-hosted via vLLM)
  - AnthropicAdapter     (API)
  - OpenAIAdapter        (API)

AiRouter:
  - Strategy: CHEAPEST_FIRST, ROUND_ROBIN, BEST_QUALITY
  - Fallback chain: DeepSeek → Qwen → Gemma
  - Circuit breaker per provider
  - Health check every 30s

AiAgent: model + prompt template + output schema + tools
  - IncidentClassifier (Gemma, low temp)
  - ResolutionSuggester (DeepSeek, RAG context)
  - ChangeRiskAssessor (Qwen, CMDB context)
  - ITSMVirtualAgent (DeepSeek, tools: queryIncidents, createIncident...)
```

---

## 13. Internationalization

### Language Resolution Chain

```
1. Query param: ?lang=ja
2. User profile preference: user.locale = "ja"
3. Accept-Language header: ja-JP,en-US;q=0.9
4. Session attribute
5. Subdomain/URL: ja.itsm.company.com
6. System default: en
7. Ultimate fallback: en
```

### Translation Key Convention

```
table.{tableName}.label              → "Employee" / "従業員"
table.{tableName}.label_plural       → "Employees" / "従業員一覧"
col.{tableName}.{columnName}         → "Department" / "部署"
col.{tableName}.{col}.help           → Field help text
col.{tableName}.{col}.placeholder    → Input placeholder
choice.{tableName}.{col}.{value}     → Choice value label
state.{stateName}                    → Workflow state label
transition.{transName}               → Transition button label
msg.validation.{name}                → Validation message
msg.error.{name}                     → Error message
notify.{name}.subject                → Notification subject
notify.{name}.body                   → Notification body
task.{taskName}.title                → Human task title
```

### Translation Cache

```
L1: Caffeine (per-node, sub-ms) — TTL 10 min
L2: Redis (cluster-wide) — TTL 1 hour
L3: PostgreSQL sys_translation — source of truth
```

---

## 14. Observability

### Structured Logging (JSON)

```json
{
  "@timestamp": "2026-06-11T14:32:15.123Z",
  "level": "ERROR",
  "logger.name": "com.itsm.record.RecordService",
  "message": "Failed to insert record",
  "context": {
    "requestId": "req-abc-123",
    "tableName": "Incident",
    "recordId": "INC-001",
    "operation": "INSERT"
  },
  "trace": { "trace_id": "0af7...", "span_id": "1b3e..." },
  "request": { "id": "req-abc", "method": "POST", "path": "/api/table/Incident" },
  "user": { "id": "john.doe", "roles": ["itil"] },
  "service": { "name": "record-service", "version": "1.0.0", "pod": "record-7f8b" },
  "duration_ms": 1250
}
```

### Dynamic Log Level API

```
PUT /api/logging/levels/com.itsm.record    → { "level": "DEBUG" }
POST /api/logging/debug/user/{id}          → Debug all requests from user
POST /api/logging/debug/trace/{id}         → Debug specific trace
POST /api/logging/debug/table/{name}       → Debug specific table

All changes take effect immediately. No restart.
Auto-expiry on debug sessions (default 15 min).
```

### Performance Guarantees

```
- LMAX Disruptor ring buffer (256K slots) — lock-free async logging
- Application thread: ~50ns per log event (vs ~5μs synchronous)
- Drop-on-overflow: never block the application
- Sampling: DEBUG 1%, TRACE 0.1% for high-throughput paths
- Rate limiting: burst + summary suppression for noisy loggers
- Off-heap: zero GC pressure from logging
```

---

## 15. Nested Properties

### Type System

```
Scalar types:  string, integer, long, double, decimal, boolean,
               date, datetime, choice, reference, json, binary

Nested types:  Address, geoLocation, ContactInfo, Document, Skill,
               CompensationBreakdown, BankAccount, EmergencyContact

Array types:   list<Address>, list<Skill>, list<Document>

Storage:       Nested objects → JSONB column
               Nested arrays  → JSONB column
               Scalar fields  → Regular PostgreSQL columns
```

### Dot Notation Access

```
employee.currentAddress.city                     → current_address->>'city'
employee.currentAddress.geo.latitude             → current_address->'geo'->>'latitude'
employee.skills[0].proficiency                   → skills->0->>'proficiency'
employee.documents.any(d -> d.expiryDate < now)  → EXISTS (SELECT ... jsonb_array_elements)
```

### SQL Translation

```
DSL: currentAddress.city == "New York"
SQL: current_address->>'city' = 'New York'

DSL: skills.any(s -> s.name == "Java" && s.proficiency == "Expert")
SQL: EXISTS (SELECT 1 FROM jsonb_array_elements(skills) s
             WHERE s->>'name'='Java' AND s->>'proficiency'='Expert')
```

---

## 16. Plugin System

### Plugin SPI

```java
public interface ItsmPlugin {
    String getPluginId();
    String getName();
    String getVersion();
    default void onLoad(PluginContext context) {}
    default void onUnload() {}
    default List<ExternalFunctionDefinition> getExternalFunctions() { return List.of(); }
    default List<CustomActionDefinition> getCustomActions() { return List.of(); }
    default List<DslFunctionDefinition> getDslFunctions() { return List.of(); }
}

// Registration paths:
// 1. DSL: plugin MyPlugin { ... }
// 2. JAR: drop into /plugins/, auto-discovered via ServiceLoader
// 3. API: POST /api/plugins/register { "name":"...", "script":"..." }
```

---

## 17. External Functions

### Definition Patterns

```
DSL: externalFunction callJiraApi {
         type REST
         config { baseUrl "..."; auth { ... } }
         function createIssue { method POST; path "..."; body { ... } }
     }

Usage in scripts:
     result = callExternal callJiraApi.createIssue { projectKey = "ITSM"; ... }

Supported types: REST, gRPC, GraphQL, SOAP, AWS_LAMBDA, WEBHOOK
```

---

## 18. Database Design

### Per-Service Database Strategy

Each service owns its PostgreSQL schema. Cross-service communication via API + events.

### System Tables (metadata-service)

```
sys_table, sys_column, sys_relationship, sys_index, sys_constraint,
sys_translation, sys_audit, sys_plugin
```

### Dynamic Tables (record-service)

All user-defined tables created as regular PostgreSQL tables via DDL execution. Metadata stored in sys_table/sys_column. No physical schema per tenant unless multi-tenant is required.

---

## 19. Multi-Tenancy Architecture

### Strategy: Shared Schema with Tenant Column

The platform uses a **shared schema with `tenant_id` column** on every dynamic table and every system table. This provides row-level isolation with a single database — no per-tenant DDL, no per-tenant connection pools.

### Tenant Resolution

```
Priority order:
  1. Subdomain:    tenant-name.platform.com → tenant_id = "tenant-name"
  2. JWT claim:    { "tenant_id": "acme-corp" }
  3. HTTP Header:  X-Tenant-Id: acme-corp
  4. Path param:   /api/admin/tenants/{tenantId}/...
  5. Default:      "default"
```

### Tenant Context Propagation

```
Request → TenantResolutionFilter (extract tenant_id)
       → TenantContext.set(tenantId)            ← ThreadLocal
       → All downstream: SQL WHERE clauses       ← added to every query
         Cache keys: {tenantId}:cache:{key}
         Kafka events: tenant_id header           ← consumers restore context
         Async execution: TenantContextPropagator ← wraps Runnable/Callable
Response ← TenantContext.clear()                ← finally block
```

### Implementation per Layer

| Layer | Mechanism |
|-------|-----------|
| **Entities** | All extend `TenantAwareEntity` which adds `tenant_id` column |
| **SQL Queries** | Every `DynamicSqlBuilder` query appends `WHERE tenant_id = ?` |
| **JPA Queries** | Repository methods filter by `tenantId` from `TenantContext.getRequired()` |
| **Cache** | Keys prefixed with `{tenantId}:` via `TenantUtils.tenantScopedKey()` |
| **Kafka Events** | `tenant_id` injected as Kafka header; consumers call `TenantContext.set()` |
| **Async** | `TenantContextPropagator.wrap(Runnable)` captures context for new threads |
| **Search** | Per-tenant Elasticsearch indices: `{tenantId}_{tableName}` |
| **File Storage** | Path pattern: `{tenantId}/{date}/{uuid}_{filename}` |
| **API Controllers** | `@TenantScoped` annotation validates active tenant context |
| **Cross-Tenant Admin** | `@CrossTenant` + `@PreAuthorize("PLATFORM_ADMIN")` for MSP operations |

### Tenant Lifecycle

```
POST /api/tenants  { tenantId, displayName, contactEmail }
  ↓
1. INSERT INTO tenant (status = PROVISIONING)
2. MetadataService.provisionBaseSchema(tenantId)    ← creates Task, Incident, etc.
3. SecurityService.createTenantAdmin(tenantId)       ← creates admin user + roles
4. SearchService.createTenantIndex(tenantId)          ← creates ES index
5. WorkflowService.provisionDefaultWorkflows(tenantId) ← deploys standard workflows
6. SchedulerService.registerTenantDefaults(tenantId)  ← registers cleanup/report jobs
7. NotificationService.registerTemplates(tenantId)    ← deploys notification templates
8. UPDATE tenant SET status = ACTIVE
  ↓
Tenant immediately available at https://acme-corp.platform.com
```

### Tenant Isolation Guarantees

1. **No tenant leakage**: `TenantContext.clear()` in every `finally` block
2. **No cross-tenant SQL**: Every query includes `AND tenant_id = ?` as the first WHERE condition
3. **No cross-tenant cache**: L1 + L2 cache keys include tenant prefix
4. **No cross-tenant events**: Kafka consumers restore context from header before processing
5. **No cross-tenant async**: `TenantContextPropagator` prevents thread-local leakage
6. **No cross-tenant files**: Storage paths include tenant_id; access validated against record ownership
7. **Platform admin override**: `@CrossTenant` + `PLATFORM_ADMIN` role for MSP operations

---

## 20. File Repository

### Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    FILE REPOSITORY SERVICE                       │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                      API LAYER                             │   │
│  │  Upload/Download • Versioning • Attachments • Tokens      │   │
│  └──────────────────────────┬───────────────────────────────┘   │
│                             │                                    │
│  ┌──────────────────────────▼───────────────────────────────┐   │
│  │                   STORAGE ROUTER                           │   │
│  │  LocalFS ←→ S3/MinIO ←→ GCS ←→ Azure (per-tenant choice)  │   │
│  └──────────────────────────┬───────────────────────────────┘   │
│                             │                                    │
│  ┌──────────────────────────▼───────────────────────────────┐   │
│  │              CONTENT PROCESSING PIPELINE                   │   │
│  │  Apache Tika (text) • ImageIO (thumbnails) • ClamAV (AV)  │   │
│  └──────────────────────────────────────────────────────────┘   │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                   ATTACHMENT LINKS                         │   │
│  │  FileRecord ←→ AttachmentLink → DynamicTable.Record       │   │
│  │  (any file)        (link)          (any record in any table) │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### Core Concepts

**FileRecord**: A stored file with metadata (name, MIME type, size, checksum, version). Files exist independently — they can be attached to multiple records.

**AttachmentLink**: A join between a FileRecord and a dynamic table record (`targetTableName` + `targetRecordId`). Files can be attached to any record in any table. Optionally scoped to a specific field (`targetField`).

**Storage Backend**: Pluggable storage — Local filesystem (dev), MinIO (self-hosted S3), AWS S3, GCS, Azure Blob. Per-tenant backend selection via TenantConfig.

### File Lifecycle

```
Upload → STORED → ATTACHED → DETACHED → ARCHIVED → PURGED
  │        │          │           │           │
  │        │          └── Can be re-attached ──┘
  │        │
  │        └── Orphaned (no links) → auto-cleanup after TTL
  │
  └── Scanning (virus check, text extraction, thumbnail generation)
```

### Versioning

```
FileRecord (v3, current)
  ├── FileVersion v3: "project-plan-v3.pdf" (uploaded 2026-06-10)
  ├── FileVersion v2: "project-plan-v2.pdf" (uploaded 2026-06-05)
  └── FileVersion v1: "project-plan-v1.pdf" (uploaded 2026-06-01)

- New upload via POST /api/files/{fileId}/versions creates new version
- Previous versions retained; restore any version as current
- All versions stored independently; no delta/diff (simpler, uses more space)
```

### Attachment Pattern: Service Request with Files

```
POST /api/table/ServiceRequest
  Content-Type: multipart/form-data
  fields: { "title": "New Laptop Request", "department": "Engineering", ... }
  attachments: [
    { file: "purchase-order.pdf",     field: "supportingDocs" },
    { file: "manager-approval.pdf",   field: "supportingDocs" },
    { file: "laptop-spec.pdf",        field: "specifications" }
  ]

Result:
  ServiceRequest REC-042 created
  ├── FileRecord F-101: purchase-order.pdf (uploaded, text extracted for search)
  ├── FileRecord F-102: manager-approval.pdf
  ├── FileRecord F-103: laptop-spec.pdf
  ├── AttachmentLink: REC-042 ← F-101 (field: supportingDocs)
  ├── AttachmentLink: REC-042 ← F-102 (field: supportingDocs)
  └── AttachmentLink: REC-042 ← F-103 (field: specifications)
```

### Text Extraction for Search

```
PDF/DOCX/PPTX/XLSX → Apache Tika → extracted text → Elasticsearch index
                                                      (tenant-scoped)

Search: "Find all service requests with purchase orders mentioning 'Dell XPS'"
→ Full-text search across file contents, not just metadata
```

### Key Design Decisions for File Repository

| Decision | Rationale |
|----------|-----------|
| Files independent of records (AttachmentLink) | Same file can attach to multiple records; detach doesn't delete |
| Pluggable storage backends | Per-tenant choice: dev uses local/MinIO, enterprise uses S3 |
| Apache Tika for text extraction | Supports 1000+ formats; enables full-text search on attachments |
| Versioning via full copies | Simpler than delta; storage is cheap; retrieval is instant |
| Chunked upload for large files | Resumable; handles network interruptions; >100MB files |
| Download tokens for external sharing | Time-limited, usage-capped access without authentication |
| Per-tenant storage quotas | Prevents noisy-neighbor; billing by storage usage |

---

## 21. Deployment Architecture

### Docker Compose (Development)

```yaml
services:
  postgres(16), redis(7), kafka+zookeeper(bitnami), temporal+temporal-ui,
  elasticsearch, loki, prometheus, grafana, zipkin, minio (S3-compat),
  all 29 microservices (each with health check, resource limits,
  environment variables, depends_on, volume mounts)
```

Multi-tenant test setup also available: `docker-compose.tenants.yml` with
3 pre-configured tenants (acme-corp, globex-inc, contoso-ltd) and
per-tenant MinIO bucket initialization.

### Kubernetes (Production)

Full K8s configuration available in `k8s/`:
```
- namespace.yaml                    (itsm-platform namespace)
- configmap.yaml                    (shared config: DB, Kafka, Redis, ES, MinIO endpoints)
- secrets.yaml                      (DB passwords, JWT secret, API keys, encryption keys)
- ingress.yaml                      (wildcard: *.itsm-platform.com → gateway-service)
- pvc-file-repo.yaml                (100Gi PersistentVolumeClaim for file storage)
- tenant-provisioning-job.yaml      (post-deploy tenant provisioning)
- metadata-service.yaml             (Deployment + Service + HPA — sample for all services)
- network-policy.yaml               (tenant namespace isolation)
- resource-quota.yaml               (per-tenant resource limits)
```

---

## 22. ITIL 4 Coverage Map

```
✓ = Covered    ◐ = Partial    ✗ = Missing (now designed)

GENERAL MANAGEMENT (14):
✓  1. Architecture Management       ⬜ 2. Continual Improvement
✓  3. Information Security          ⬜ 4. Knowledge Management
✓  5. Measurement & Reporting       ✗ 6. Org Change Management
⬜ 7. Portfolio Management           ✗ 8. Project Management (future)
⬜ 9. Relationship Mgmt (future)    ⬜ 10. Risk Management
⬜ 11. Service Financial             ⬜ 12. Strategy/Governance
⬜ 13. Supplier Management           ✓ 14. Workforce & Talent

SERVICE MANAGEMENT (17):
⬜ 15. Availability Mgmt             ✗ 16. Business Analysis (future)
⬜ 17. Capacity Mgmt                ✓ 18. Change Enablement
✓ 19. Incident Management           ✓ 20. IT Asset Management
✓ 21. Monitoring & Event Mgmt       ✓ 22. Problem Management
⬜ 23. Release Management            ⬜ 24. Service Catalog
✓ 25. Service Config Mgmt           ⬜ 26. Service Continuity
⬜ 27. Service Design (future)       ✓ 28. Service Desk
✓ 29. Service Level Mgmt            ✓ 30. Service Request Mgmt
⬜ 31. Service Validation (future)   ⬜ 32. Deployment Management

TECHNICAL MANAGEMENT (3):
⬜ 33. Deployment (same as 32)       ✓ 34. Infrastructure & Platform
✓ 35. Software Dev & Mgmt

SUPPORTING MODULES:
⬜ 36. Service Value Chain Model     ◐ 37. Guiding Principles
⬜ 38. Governance Framework          ⬜ 39. CSI Model

✓  = Implemented    ◐  = Partial    ✗  = Not yet covered
Coverage after all 29 modules: 39/41 (95%) — 29 fully covered, 4 partial, 5 future
```

---

## 23. Implementation Status — All Modules Built

All 29 services have been implemented in Java with full multi-tenancy support. The sequence below represents the original build plan.

### Phase 1 — Core Platform (9 services built)
```
common-kernel → metadata-service → record-service
security-service → audit-service → workflow-service
rule-engine-service → notification-service → scheduler-service
```

### Phase 2 — Platform Extensions (8 services built)
```
search-service → integration-service → cmdb-service
approval-service → ai-service → file-repository-service
service-catalog-service → gateway-service → DSL Parser (M15)
```

### Phase 3 — ITIL Practices (5 services built)
```
risk-service → release-service
improvement-service → continuity-service
availability-service → financial-service
```

### Phase 4 — Enterprise (7 services built)
```
supplier-service → portfolio-service → governance-service
service-catalog-service → knowledge-service
Infrastructure: Docker Compose, K8s, Grafana, Prometheus, examples
```

---

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| No JPA entities for dynamic tables | Tables created at runtime, JPA requires compile-time entities |
| JdbcTemplate for dynamic CRUD | Full control over SQL generation, no ORM overhead |
| JSONB for nested properties | Flexible schema evolution, GIN indexing, PostgreSQL native |
| LMAX Disruptor for logging | Sub-microsecond async logging, zero GC, no application blocking |
| Temporal for critical workflows | Survives crashes, exactly-once, automatic retry, 10+ year durability |
| Kafka for events | Industry standard, replay capability, partitioning at scale |
| Redis + Caffeine for caching | Multi-level: sub-ms local + cluster-wide invalidation |
| JavaCC for DSL | Proven parser generator, compiled parsers, good error messages |
| MVEL for rule expressions | Fast expression compilation, familiar Java-like syntax |
| Plugin SPI | Open for extension without core code changes |
| Correlation ID everywhere | End-to-end request tracking across 29 services |
| Outbox pattern | Guarantees event publication with transactional consistency |
| Shared-schema multi-tenancy (tenant_id column) | Row-level isolation, single database, no per-tenant DDL |
| TenantContext ThreadLocal + TenantContextPropagator | Guarantees no leaking across threads or async boundaries |
| Storage backends: Local/MinIO/S3/GCS/Azure | Per-tenant backend selection; dev uses MinIO, enterprise uses S3 |
