# Database Trigger Architecture - Visual Diagrams

## System Component Interaction

```
┌──────────────────────────────────────────────────────────────────────────┐
│                         CLIENT REQUEST                                   │
│  POST /api/table/Incident { priority: "P1", status: "New" }              │
└────────────────────────────┬─────────────────────────────────────────────┘
                             │
                             ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                  RECORD SERVICE (API Layer)                               │
│  GenericRecordController.create(tableName, fields)                        │
└────────────────────────────┬─────────────────────────────────────────────┘
                             │
                             ▼
      ┌──────────────────────────────────────────────┐
      │ CALL RULE ENGINE (BEFORE_INSERT Phase)      │
      │                                               │
      │  RuleExecutor.executeRules(                  │
      │    tableName: "Incident"                     │
      │    triggerType: "BEFORE_INSERT"              │
      │    current: {...}                            │
      │    previous: {}                              │
      │  )                                            │
      └──────────────┬───────────────────────────────┘
                     │
                     ▼
    ┌────────────────────────────────────────┐
    │ 1. RuleRegistry.getRules()              │
    │    DB Query by (table, trigger, tenant) │
    │    Result: [Rule1, Rule2, Rule3]        │
    │                                         │
    │ 2. FOR EACH rule (by executionOrder):   │
    │                                         │
    │    ┌──────────────────────────────────┐ │
    │    │ ConditionEvaluator.evaluate()    │ │
    │    │ Input: MVEL expression           │ │
    │    │ Output: boolean                  │ │
    │    └──────────────┬───────────────────┘ │
    │                   │                      │
    │                   ▼                      │
    │    IF condition == TRUE                 │
    │            │                            │
    │            ▼                            │
    │    ┌──────────────────────────────────┐ │
    │    │ ActionEvaluator.evaluate()       │ │
    │    │ Modify current record fields     │ │
    │    │ Side effects (notifications, ..) │ │
    │    └──────────────────────────────────┘ │
    │                                         │
    │    ELSE continue to next rule            │
    │                                         │
    │ 3. Return modified current              │
    └────────────────────────────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │  EXECUTE DATABASE OPERATION                  │
      │  INSERT INTO incident (...) VALUES (...)     │
      └────────────────────────────√────────────────┘
                     │
                     ▼
      ┌──────────────────────────────────────────────┐
      │ CALL RULE ENGINE (AFTER_INSERT Phase)       │
      │                                               │
      │  RuleExecutor.executeRules(                  │
      │    tableName: "Incident"                     │
      │    triggerType: "AFTER_INSERT"               │
      │    current: {..., sys_id: "INC-456"}        │
      │    previous: {}                              │
      │  )                                            │
      │                                               │
      │  (Same process as BEFORE, but no             │
      │   record modification allowed)               │
      └──────────────┬─────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────────────────────────┐
│                     HTTP RESPONSE (201 Created)                           │
│  { sys_id: "INC-456", priority: "P1", status: "New", ... }              │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## RuleExecutor Internal Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                   RuleExecutor.executeRules()                   │
│                                                                  │
│  Input:                                                         │
│    tableName: String                                            │
│    triggerType: String (BEFORE_INSERT, etc.)                   │
│    current: Map<String, Object>                                 │
│    previous: Map<String, Object>                               │
└────────────────────┬────────────────────────────────────────────┘
                     │
                     ▼
        ┌─────────────────────────────┐
        │ Get TenantContext.tenantId  │
        └────────────┬────────────────┘
                     │
                     ▼
    ┌───────────────────────────────────────────┐
    │ RuleRegistry.getRules(                    │
    │     tenantId,                             │
    │     tableName,                            │
    │     triggerType                           │
    │ )                                          │
    │                                           │
    │ [Cached lookup]                           │
    │  → SELECT * FROM business_rule            │
    │    WHERE table_name = ?                   │
    │      AND trigger_type = ?                 │
    │      AND tenant_id = ?                    │
    │      AND is_active = true                 │
    │    ORDER BY execution_order ASC           │
    │                                           │
    │  Result: List<Rule>                       │
    └────────────────┬────────────────────────┘
                     │
                     ▼
        ┌──────────────────────────────┐
        │ IF list is empty → return    │
        │    original current          │
        └────────────────┬─────────────┘
                         │ (non-empty)
                         ▼
        ┌──────────────────────────────────────┐
        │ Create RuleContext:                  │
        │   tenantId                           │
        │   tableName                          │
        │   triggerType                        │
        │   current (mutable Copy)             │
        │   previous                           │
        │   session                            │
        └────────────────┬─────────────────────┘
                         │
                         ▼
    ┌───────────────────────────────────────────┐
    │ FOR EACH rule IN rules (by executionOrder)│
    │                                           │
    │  ┌─────────────────────────────────────┐  │
    │  │ IF !rule.isActive()                 │  │
    │  │     continue (skip)                 │  │
    │  └──────────────┬──────────────────────┘  │
    │                 │ (active)                │
    │                 ▼                         │
    │  ┌─────────────────────────────────────┐  │
    │  │ ConditionEvaluator.evaluate(        │  │
    │  │     rule.getConditionExpression(),  │  │
    │  │     context                         │  │
    │  │ )                                    │  │
    │  │                                      │  │
    │  │ Returns: boolean                     │  │
    │  └──────────────┬──────────────────────┘  │
    │                 │                         │
    │                 ▼                         │
    │  ┌─────────────────────────────────────┐  │
    │  │ IF conditionMet == true             │  │
    │  │                                      │  │
    │  │    log.debug("Rule '{}' triggered   │  │
    │  │               for {}.{} ({})",      │  │
    │  │               rule, table,          │  │
    │  │               trigger, tenant)      │  │
    │  │                                      │  │
    │  │    executeActions(                  │  │
    │  │        rule,                        │  │
    │  │        context,                     │  │
    │  │        current                      │  │
    │  │    )                                 │  │
    │  │           │                          │  │
    │  │           ▼                          │  │
    │  │    Parse rule.actions (JSON)        │  │
    │  │    FOR EACH action:                 │  │
    │  │        actionEvaluator.evaluate(...) │  │
    │  │                                      │  │
    │  │    Action types:                    │  │
    │  │    SET_FIELD    → modify current    │  │
    │  │    THROW_ERROR  → throw exception   │  │
    │  │    SEND_NOTIFY  → async call        │  │
    │  │    RUN_SCRIPT   → execute MVEL      │  │
    │  │    CALL_API     → HTTP POST         │  │
    │  │    CALL_WORKFLOW→ trigger workflow  │  │
    │  │                                      │  │
    │  └─────────────────────────────────────┘  │
    │                 │                         │
    │  ┌─────────────────────────────────────┐  │
    │  │ ELSE (condition not met)            │  │
    │  │     continue to next rule           │  │
    │  └─────────────────────────────────────┘  │
    │                                           │
    └───────────────────┬───────────────────────┘
                        │
                        ▼
        ┌──────────────────────────────────┐
        │ RETURN modified current record   │
        │ (original if not modified)       │
        └──────────────────────────────────┘
```

---

## Rule Matching & Caching

```
┌──────────────────────────────────────────────────────────┐
│                   RuleRegistry (Singleton)               │
│                                                          │
│  Private Map<String, List<Rule>> cache                  │
│                                                          │
│  Cache Key: "tenant-001|Incident|BEFORE_INSERT"         │
│  Cache Key: "tenant-001|Incident|AFTER_INSERT"          │
│  Cache Key: "tenant-001|Change|BEFORE_UPDATE"           │
│  ...                                                    │
│                                                          │
│  getRules(tenantId, tableName, triggerType)             │
│  ├─ Construct cache key                                 │
│  ├─ Check cache                                         │
│  │  ├─ HIT: return List<Rule>                           │
│  │  └─ MISS:                                            │
│  │      ├─ Query database:                              │
│  │      │   SELECT * FROM business_rule                 │
│  │      │   WHERE table_name = ?                        │
│  │      │     AND trigger_type = ?                      │
│  │      │     AND tenant_id = ?                         │
│  │      │     AND is_active = true                      │
│  │      │   ORDER BY execution_order ASC                │
│  │      ├─ Put in cache                                 │
│  │      └─ Return List<Rule>                            │
│  │                                                      │
│  invalidate(tenantId, tableName)                        │
│  ├─ Called when rule is created/updated/deleted         │
│  ├─ Removes all keys matching:                          │
│  │  "tenantId|tableName|*"                              │
│  └─ Next query will refresh cache                       │
│                                                          │
└──────────────────────────────────────────────────────────┘
```

---

## ConditionEvaluator: MVEL Expression Compilation

```
┌──────────────────────────────────────────────────────────┐
│              ConditionEvaluator                           │
│                                                          │
│  Input: String expression = "current.priority == 'P1'"  │
│                                                          │
│  Process:                                                │
│  ├─ Compile MVEL expression (once)                       │
│  │  └─ CompiledExpression = mvel.compileExpression(...)  │
│  │                                                       │
│  ├─ Store compiled expression for reuse                  │
│  │  └─ MVEL compilation cache                            │
│  │                                                       │
│  └─ Evaluate expression (per invocation)                 │
│     ├─ Create VariableResolverFactory                    │
│     ├─ Bind variables:                                   │
│     │  current    → context.current                      │
│     │  previous   → context.previous                     │
│     │  tenantId   → context.tenantId                     │
│     │  tableName  → context.tableName                    │
│     │  triggerType→ context.triggerType                  │
│     │  session    → context.session                      │
│     │                                                    │
│     └─ Execute compiled expression against context       │
│        └─ Result: boolean                                │
│              true  → execute actions                     │
│              false → skip rule                           │
│                                                          │
│  Supported MVEL Features:                                │
│  ├─ Comparisons: ==, !=, <, >, <=, >=                    │
│  ├─ Logical: &&, ||, !                                   │
│  ├─ Property access: object.property                     │
│  ├─ Method calls: object.method()                        │
│  ├─ Function calls: functionName(args)                   │
│  ├─ Array access: array[0]                               │
│  ├─ Collections: list.contains(), map.keySet()           │
│  └─ Math: +, -, *, /, %                                  │
│                                                          │
└──────────────────────────────────────────────────────────┘
```

---

## ActionEvaluator: Action Execution

```
┌────────────────────────────────────────────────────────────┐
│           ActionEvaluator.evaluate(action, context)        │
│                                                            │
│  Input: RuleAction = {                                     │
│      type: "SET_FIELD",                                    │
│      target: "priority",                                   │
│      expression: "'P1'",                                   │
│      configuration: {}                                     │
│  }                                                          │
│                                                            │
│  Switch on action.type:                                    │
│                                                            │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ case SET_FIELD:                                     │   │
│  │   field = action.target  → "priority"              │   │
│  │   value = evaluate(action.expression, context)     │   │
│  │   record.put(field, value)                         │   │
│  │   [Modifies the record in-hand]                    │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                            │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ case THROW_ERROR:                                   │   │
│  │   msg = action.expression                          │   │
│  │   throw new RuleViolationException(msg)            │   │
│  │   [Blocks DB operation for BEFORE_* triggers]      │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                            │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ case SEND_NOTIFICATION:                             │   │
│  │   template = action.target                         │   │
│  │   notificationService.sendAsync(                    │   │
│  │       template, context                            │   │
│  │   )                                                 │   │
│  │   [Async, non-blocking]                            │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                            │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ case RUN_SCRIPT:                                    │   │
│  │   script = action.expression  (MVEL code)          │   │
│  │   result = mvelEngine.eval(script, context)        │   │
│  │   [Can access context, call functions]             │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                            │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ case CALL_API:                                      │   │
│  │   url = action.target                              │   │
│  │   method = config.method                           │   │
│  │   body = action.expression                         │   │
│  │   httpClient.request(method, url, body)            │   │
│  │   [Async REST call]                                │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                            │
│  ┌─────────────────────────────────────────────────────┐   │
│  │ case CALL_WORKFLOW:                                 │   │
│  │   workflow = action.target                         │   │
│  │   workflowService.start(workflow, recordId)        │   │
│  │   [Create workflow instance]                       │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                            │
└────────────────────────────────────────────────────────────┘
```

---

## Database Schema

```
business_rule Table:

sys_id (PK)
├─ UUID
└─ Example: 550e8400-e29b-41d4-a716-446655440000

name
├─ VARCHAR(128)
└─ Example: "AutoEscalate"

table_name (FK)
├─ VARCHAR(255)
└─ Example: "Incident"

trigger_type (Enum)
├─ VARCHAR(20)
└─ Values: BEFORE_INSERT, AFTER_INSERT, BEFORE_UPDATE,
          AFTER_UPDATE, BEFORE_DELETE, AFTER_DELETE, ON_QUERY

execution_order (Composite Key)
├─ INTEGER
└─ Rules execute in ascending order

is_active
├─ BOOLEAN DEFAULT true
└─ Controls whether rule is evaluated

condition_expression
├─ TEXT (MVEL syntax)
├─ Example: "current.impact == 'Enterprise'"
└─ Compiled and cached in memory

actions
├─ JSONB (JSON Array)
├─ Example: [
│     {"type":"SET_FIELD","target":"priority","expression":"'P1'"},
│     {"type":"SET_FIELD","target":"assignedGroup","expression":"'CAB'"}
│   ]
└─ Parsed and executed per rule match

description
├─ VARCHAR(1000)
└─ Human-friendly documentation

error_message
├─ VARCHAR(500)
└─ Optional message for THROW_ERROR actions

tenant_id (FK)
├─ VARCHAR(32)
└─ Multi-tenancy: isolates rules by tenant

Unique Constraint:
  (tenant_id, table_name, trigger_type, execution_order)
```

---

## Execution Timeline

```
Timeline (absolute ↓ time)
│
│ T0: REST Request arrives
│    POST /api/table/Incident { priority: "P1", ... }
│
├─ T1: BEFORE_INSERT triggers execute
│  ├─ Rule 1 (order 1): Check... → false, skip
│  ├─ Rule 2 (order 2): Check... → true, execute ✅
│  │   └─ Action: SET_FIELD priority = "P1"
│  ├─ Rule 3 (order 3): Check... → false, skip
│  └─ Return modified record
│
├─ T2: Database INSERT executed
│  └─ INSERT INTO incident (...) VALUES (...)
│     [sys_id generated, transaction committed]
│
├─ T3: AFTER_INSERT triggers execute
│  ├─ Rule 1 (order 1): SEND_NOTIFICATION
│  │   └─ Async: enqueue notification
│  ├─ Rule 2 (order 2): RUN_SCRIPT
│  │   └─ Call workflow service
│  └─ Return (cannot modify record)
│
├─ T4: HTTP Response (201 Created)
│  └─ Return record with sys_id and all fields
│
└─ T5+: Async operations complete
   ├─ Notification service sends email
   ├─ Workflow starts asynchronously
   └─ External integrations process webhooks
```

---

## Cache Invalidation Flow

```
When Rule is Created/Updated/Deleted:
──────────────────────────────────────

User POST /api/rules
    ↓
RuleController.createRule(rule)
    ├─ repository.save(rule)  → DB write
    └─ registry.invalidate(
           rule.getTenantId(),
           rule.getTableName()
       )
           ↓
           FOR EACH trigger type (BEFORE_INSERT, AFTER_INSERT, etc.):
               cache.remove("tenant-001|Incident|BEFORE_INSERT")
               cache.remove("tenant-001|Incident|AFTER_INSERT")
               ...
           ↓
           Next rule execution: cache MISS
           └─ Fetch from DB again
           └─ Populate cache with fresh rules
```

---

## Multi-Tenant Isolation

```
Tenant Context Propagation:

HTTP Request (X-Tenant-Id: tenant-001)
    ↓
TenantResolutionFilter
    ├─ Extract X-Tenant-Id header
    └─ TenantContext.set("tenant-001")
    ↓
RuleExecutor.executeRules()
    ├─ String tenantId = TenantContext.getRequired()
    │   "tenant-001"
    ├─ RuleRegistry.getRules(
    │     "tenant-001",
    │     "Incident",
    │     "BEFORE_INSERT"
    │   )
    │
    │   SQL:
    │   SELECT * FROM business_rule
    │   WHERE table_name = "Incident"
    │     AND trigger_type = "BEFORE_INSERT"
    │     AND tenant_id = "tenant-001"  ← Isolation!
    │     AND is_active = true
    │
    └─ Cache key: "tenant-001|Incident|BEFORE_INSERT"
```

---

## Performance Characteristics

```
Operation                    Time      Notes
──────────────────────────────────────────────────────────
Rule cache HIT              ~1ms      In-memory lookup
Rule cache MISS             ~50ms     DB query + cache populate
Condition evaluation        ~0.5ms    Per rule
MVEL compilation (first)    ~10ms     Then cached
MVEL evaluation (cached)    ~0.5ms    Per invocation
Database INSERT             ~20ms     Including trigger overhead
ASYNC notification send     ~5ms      Queued, not blocking
Total for INSERT+rules      ~100ms    With 5 rules
────────────────────────────────────────────────────────────
Bottleneck: Database queries (if cache miss)
Optimization: Rules stay cached during high volume
```


