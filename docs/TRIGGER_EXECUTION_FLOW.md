# How Database Operation Triggers Are Executed - Complete Flow

## Executive Summary

When a record is **inserted**, **updated**, or **deleted** in any dynamic table, the system automatically executes matching **business rules** based on:
1. **Table name** 
2. **Trigger type** (BEFORE_INSERT, AFTER_UPDATE, etc.)
3. **Rule condition** evaluation

This document explains the complete flow from database operation to rule execution.

---

## Complete Execution Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 1: DATABASE OPERATION INITIATED                                │
│                                                                      │
│ POST /api/table/Incident (create new incident)                      │
│ PATCH /api/table/Incident/INC-123 (update incident)                 │
│ DELETE /api/table/Incident/INC-123 (delete incident)                │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 2: DETERMINE TRIGGER TYPES                                     │
│                                                                      │
│ Operation        → Trigger Types                                     │
│ ─────────────────────────────────────                                │
│ INSERT           → BEFORE_INSERT → [DB INSERT] → AFTER_INSERT       │
│ UPDATE           → BEFORE_UPDATE → [DB UPDATE] → AFTER_UPDATE       │
│ DELETE           → BEFORE_DELETE → [DB DELETE] → AFTER_DELETE       │
│ QUERY            → ON_QUERY (applied to result set)                 │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 3: CALL RULE ENGINE - BEFORE PHASE                             │
│                                                                      │
│ RuleExecutor.executeRules(                                           │
│     tableName = "Incident"                                           │
│     triggerType = "BEFORE_INSERT"                                    │
│     current = { priority: "P1", status: "New", ... }                │
│     previous = {} (empty for INSERT)                                │
│ )                                                                    │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 4: FETCH MATCHING RULES (RuleRegistry)                         │
│                                                                      │
│ RuleRegistry.getRules(tenantId, "Incident", "BEFORE_INSERT")        │
│   ↓                                                                  │
│   SELECT * FROM business_rule                                       │
│   WHERE table_name = 'Incident'                                     │
│     AND trigger_type = 'BEFORE_INSERT'                              │
│     AND tenant_id = ?                                               │
│     AND is_active = true                                            │
│   ORDER BY execution_order ASC                                      │
│   ↓                                                                  │
│   Result: List of matching rules [AutoEscalate, SetPriority, ...]   │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 5: FOR EACH RULE - EVALUATE CONDITION                          │
│                                                                      │
│ Rule 1: AutoEscalate                                                │
│   Execution Order: 1                                                │
│   Condition: current.impact == "Enterprise"                         │
│   ↓                                                                  │
│   ConditionEvaluator.evaluate(                                      │
│       expression: "current.impact == 'Enterprise'",                 │
│       context: RuleContext { current, previous, tenantId, ... }    │
│   )                                                                  │
│   ↓                                                                  │
│   Result: false (impact was "Department", not "Enterprise")         │
│   Action: SKIP this rule, go to next                               │
│                                                                      │
│                                                                      │
│ Rule 2: SetDefaultPriority                                          │
│   Execution Order: 2                                                │
│   Condition: current.priority == null                               │
│   ↓                                                                  │
│   ConditionEvaluator.evaluate(...)                                  │
│   ↓                                                                  │
│   Result: true (priority was not provided)                          │
│   Action: EXECUTE this rule ✅                                       │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 6: EXECUTE ACTIONS FOR MATCHING RULES                          │
│                                                                      │
│ Rule 2: SetDefaultPriority                                          │
│   Actions: [                                                        │
│       { type: "SET_FIELD", target: "priority", expression: "P3" }   │
│   ]                                                                  │
│   ↓                                                                  │
│   ActionEvaluator.evaluate(action, context, record)                 │
│   ↓                                                                  │
│   For SET_FIELD: record.priority = "P3"                             │
│   ↓                                                                  │
│   result: { priority: "P3", status: "New", impact: "Department" }   │
│                                                                      │
│ Rule 3 (no condition match): SKIP                                   │
│ Rule 4 (no condition match): SKIP                                   │
│ ...                                                                  │
│                                                                      │
│ Final Record (after all BEFORE_INSERT rules): {                     │
│     priority: "P3",          ← Modified by rule 2                    │
│     status: "New",                                                  │
│     impact: "Department",                                           │
│     assignedGroup: null,     ← Could be modified by other rules     │
│     ... other fields ...                                            │
│ }                                                                    │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 7: EXECUTE DATABASE OPERATION                                  │
│                                                                      │
│ For INSERT:  INSERT INTO incident (...) VALUES (...)                │
│ For UPDATE:  UPDATE incident SET ... WHERE sys_id = ...             │
│ For DELETE:  DELETE FROM incident WHERE sys_id = ...                │
│                                                                      │
│ NOTE: Only BEFORE_* triggers can modify the record before save      │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 8: CALL RULE ENGINE - AFTER PHASE                              │
│                                                                      │
│ RuleExecutor.executeRules(                                           │
│     tableName = "Incident"                                          │
│     triggerType = "AFTER_INSERT"                                    │
│     current = { sys_id: "INC-456", priority: "P3", ... }            │
│     previous = {} (empty for INSERT)                                │
│ )                                                                    │
│                                                                      │
│ Same process as BEFORE phase, but:                                  │
│ - AFTER rules cannot modify the record (DB commit already done)      │
│ - Typically used for side effects (notifications, audits, etc.)     │
└──────────────────────────────┬──────────────────────────────────────┘
                               ↓
┌─────────────────────────────────────────────────────────────────────┐
│ STEP 9: RESPONSE RETURNED                                           │
│                                                                      │
│ HTTP Status: 201 Created                                            │
│ Body: {                                                             │
│     "sys_id": "INC-456",                                            │
│     "priority": "P3",                                               │
│     "status": "New",                                                │
│     "impact": "Department",                                         │
│     ... other fields ...                                            │
│ }                                                                    │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Key Components

### 1. RuleExecutor (rule-engine-service)

**Location:** `/home/ajaya/itilv4/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/engine/RuleExecutor.java`

**Responsibility:** 
- Orchestrates the complete rule execution pipeline
- Called before and after each CRUD operation

**Method Signature:**
```java
public Map<String, Object> executeRules(
    String tableName,                      // e.g., "Incident"
    String triggerType,                    // e.g., "BEFORE_INSERT"
    Map<String, Object> current,           // Current field values
    Map<String, Object> previous           // Previous field values (for updates)
)
```

**Flow:**
```
executeRules()
  ├─ Get tenant from TenantContext
  ├─ RuleRegistry.getRules(tenantId, tableName, triggerType)
  │  └─ Returns List of active rules (cached)
  ├─ For each rule (sorted by executionOrder):
  │  ├─ ConditionEvaluator.evaluate(rule.conditionExpression, context)
  │  │  └─ Returns true/false
  │  └─ IF condition true:
  │     └─ executeActions(rule, context, current)
  │        ├─ Parse rule.actions JSON
  │        └─ For each action:
  │           └─ ActionEvaluator.evaluate(action, context, record)
  │              ├─ SET_FIELD: Modifies current
  │              ├─ SEND_NOTIFICATION: Async notification
  │              ├─ RUN_SCRIPT: Execute MVEL script
  │              ├─ CALL_API: HTTP call to external endpoint
  │              ├─ THROW_ERROR: Validation error (blocks operation)
  │              └─ ... other actions
  └─ Return modified current
```

### 2. RuleRegistry (In-Memory Cache)

**Responsibility:** Cache rules by (tenantId, tableName, triggerType)

**Invalidation:** When a rule is created/updated/deleted, the registry is invalidated

```java
List<Rule> getRules(String tenantId, String tableName, String triggerType)
void invalidate(String tenantId, String tableName)  // Called on rule changes
```

### 3. ConditionEvaluator

**Responsibility:** Evaluate MVEL expressions against RuleContext

**Input:**
```java
String expression = "current.priority == 'P1' && current.status == 'Active'";
RuleContext context = new RuleContext(
    tenantId,
    tableName,
    triggerType,
    current,     // Map of field values
    previous,    // Map of previous values (for updates)
    session      // Additional context
);
```

**Output:** `boolean` (true = execute actions, false = skip)

### 4. ActionEvaluator

**Responsibility:** Execute the action specified in the rule

**Supported Actions:**

| Action Type | What It Does | Can be Used in | Example |
|-------------|-------------|----------------|---------|
| `SET_FIELD` | Modify a record field | BEFORE_* | `SET_FIELD priority = "P1"` |
| `SEND_NOTIFICATION` | Send notification (email/SMS/webhook) | Any | `SEND_NOTIFICATION template = "priority_changed"` |
| `RUN_SCRIPT` | Execute MVEL script | Any | `RUN_SCRIPT """ updateRelatedRecords(...); """` |
| `CALL_API` | HTTP call to external endpoint | Any | `CALL_API "https://..."` |
| `CALL_WORKFLOW` | Start/transition workflow | Any | `CALL_WORKFLOW workflow = "ChangeApproval"` |
| `THROW_ERROR` | Validation error (blocks operation) | BEFORE_* | `THROW_ERROR message = "Cannot close P1 incidents"` |

### 5. Rule Model

**Location:** `/home/ajaya/itilv4/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/model/Rule.java`

**Columns:**

| Column | Type | Purpose |
|--------|------|---------|
| `sys_id` | UUID | Primary key |
| `name` | String | Rule name (e.g., "AutoEscalate") |
| `table_name` | String | Which table this rule applies to |
| `trigger_type` | String | BEFORE_INSERT, AFTER_UPDATE, etc. |
| `execution_order` | Int | Order in which rules execute (ascending) |
| `condition_expression` | Text | MVEL condition (e.g., `current.priority == 'P1'`) |
| `actions` | JSON | Array of action definitions |
| `is_active` | Boolean | Whether rule is enabled |
| `description` | String | Human-readable description |
| `error_message` | String | Message if rule throws error |
| `tenant_id` | UUID | For multi-tenancy |

**Example Row:**
```sql
INSERT INTO business_rule (sys_id, name, table_name, trigger_type, execution_order, 
                          condition_expression, actions, is_active, tenant_id) 
VALUES (
    '550e8400-e29b-41d4-a716-446655440000',
    'AutoEscalate',
    'Incident',
    'BEFORE_INSERT',
    1,
    'current.impact == "Enterprise"',
    '[{"type": "SET_FIELD", "target": "priority", "expression": "1"}]',
    true,
    'tenant-001'
);
```

---

## Trigger Types Explained

### BEFORE_INSERT
- **When:** Before record is inserted into database
- **Can modify:** YES - Changes are saved to DB
- **Has previous:** NO - `previous` is empty
- **Use cases:**
  - Set default values
  - Generate IDs (e.g. auto-increment change numbers)
  - Validate inputs
  - Enforce business rules before save

**Example:**
```dsl
rule SetDefaultPriority {
    table Incident;
    trigger BEFORE_INSERT;
    when current.priority == null;
    then {
        SET_FIELD priority = "P3";
    }
}
```

### AFTER_INSERT
- **When:** After record is inserted (committed to DB)
- **Can modify:** NO - Record already in DB
- **Has previous:** NO
- **Use cases:**
  - Send approval notifications
  - Create related records
  - Trigger workflows
  - Cascade operations

**Example:**
```dsl
rule NotifyNewIncident {
    table Incident;
    trigger AFTER_INSERT;
    when true;
    then {
        SEND_NOTIFICATION template = "new_incident_created";
    }
}
```

### BEFORE_UPDATE
- **When:** Before record is updated in database
- **Can modify:** YES
- **Has previous:** YES - Contains old field values
- **Use cases:**
  - Validate change attempts
  - Enforce state transitions
  - Prevent invalid downgrades

**Example:**
```dsl
rule PreventStatusDowngrade {
    table Change;
    trigger BEFORE_UPDATE;
    when current.status == "Draft" && previous.status == "Approved";
    then {
        THROW_ERROR message = "Cannot downgrade from Approved to Draft";
    }
}
```

### AFTER_UPDATE
- **When:** After record is updated (committed)
- **Can modify:** NO
- **Has previous:** YES
- **Use cases:**
  - Log state transitions
  - Send notifications
  - Sync to external systems
  - Audit trail

**Example:**
```dsl
rule LogStatusChange {
    table Incident;
    trigger AFTER_UPDATE;
    when current.status != previous.status;
    then {
        RUN_SCRIPT """
            createAuditEntry({
                recordId: current.id,
                from: previous.status,
                to: current.status,
                changedBy: context.userId()
            });
        """;
    }
}
```

### BEFORE_DELETE
- **When:** Before record is deleted
- **Can modify:** N/A - Record is being deleted
- **Has previous:** YES - Contains the record being deleted
- **Use cases:**
  - Prevent deletion if conditions exist
  - Check for dependencies
  - Validation before removal

**Example:**
```dsl
rule PreventDeleteIfHasChildren {
    table Parent;
    trigger BEFORE_DELETE;
    when hasChildren(current.id);
    then {
        THROW_ERROR message = "Cannot delete parent with active children";
    }
}
```

### AFTER_DELETE
- **When:** After record is deleted (committed)
- **Can modify:** NO
- **Has previous:** YES - Contains deleted record values
- **Use cases:**
  - Cleanup related records
  - Send notifications
  - Archive data

**Example:**
```dsl
rule CleanupOnDelete {
    table Parent;
    trigger AFTER_DELETE;
    when true;
    then {
        RUN_SCRIPT """
            DELETE FROM child_table WHERE parent_id = ${current.id};
            sendNotification('parent_deleted', current.id);
        """;
    }
}
```

### ON_QUERY
- **When:** Before query results are returned
- **Can modify:** YES - Filter/mask result set
- **Has previous:** NO
- **Use cases:**
  - Row-level security
  - Field masking
  - Dynamic filtering

**Example:**
```dsl
rule SecurityFilter {
    table Employee;
    trigger ON_QUERY;
    when !user.hasRole("HR");
    then {
        SET_FIELD salary = null;  // Hide salary from non-HR users
    }
}
```

---

## RuleContext: Available Data in Conditions

When evaluating a rule condition, the following context is available:

```java
public record RuleContext(
    String tenantId,                  // Current tenant
    String tableName,                 // Table being modified
    String triggerType,               // BEFORE_INSERT, AFTER_UPDATE, etc.
    Map<String, Object> current,      // Current field values
    Map<String, Object> previous,     // Previous field values (updates/deletes)
    Map<String, Object> session       // Session context (userId, roles, etc.)
)
```

**Usage in Conditions:**

```dsl
// Access current values
when current.status == "Approved"

// Access previous values (UPDATE/DELETE only)
when previous.status != current.status

// Compare fields
when current.priority > previous.priority

// Null checks
when current.assignedTo == null && previous.assignedTo != null

// Complex logic
when (current.type == "Emergency" && current.status == "Active")
  || (previous.priority == "P1" && current.priority == "P2")

// Access nested fields
when current.address.city == "New York"

// Function calls
when hasChildren(current.id)

// String operations
when current.name.contains("urgent")

// Array operations
when current.tags.includes("critical")
```

---

## Rule Execution Order

Rules are executed in a specific sequence:

1. **Fetch:** Rules are queried from database, filtered by (tenantId, tableName, triggerType)
2. **Cache:** Results are cached by RuleRegistry for performance
3. **Sort:** Sorted by `executionOrder` column (ascending)
4. **Evaluate:** Each rule's condition is evaluated in order
5. **Execute:** Actions are executed only if condition is true
6. **Stop on Error:** If THROW_ERROR occurs in BEFORE_* trigger, process stops and operation is rolled back

**Example:**
```
UPDATE Incident SET status = "Resolved" WHERE id = "INC-123"
  ↓
BEFORE_UPDATE rules for "Incident" table:
  Rule 1: "CheckResolutionTime" (order=1)
    Condition: current.resolution_time == null → TRUE ✅
    Action: THROW_ERROR "Resolution time is required"
    ↓ OPERATION BLOCKED - Database transaction rolled back
    
  Rule 2, 3, 4... → NOT EXECUTED (stopped on error)
```

---

## Performance Considerations

### Caching Strategy

Rules are cached by `RuleRegistry` to avoid repeated database queries:

```java
Map<String, List<Rule>> cache = {
    "tenant-001|Incident|BEFORE_INSERT" → [Rule1, Rule2],
    "tenant-001|Incident|AFTER_INSERT" → [Rule3],
    "tenant-001|Change|BEFORE_UPDATE" → [Rule4, Rule5],
    ...
}
```

**Cache Invalidation:** When a rule is created/updated/deleted:
```java
registry.invalidate(tenantId, tableName)  // Invalidates all triggers for this table
```

### Condition Evaluation Performance

- MVEL expressions are compiled (not interpreted)
- Early exit if condition is false (don't evaluate actions)
- Complex conditions should use indexed fields

### Best Practices

✅ **DO:**
- Use simple conditions in frequently-triggered rules
- Put expensive operations in AFTER_* triggers (don't block DB operation)
- Order rules so early-exit conditions are first
- Cache expensive calculations

❌ **DON'T:**
- Use complex MVEL scripts in conditions
- Call external APIs in BEFORE_* triggers
- Have circular rule dependencies (Rule A triggers Rule B which triggers Rule A)

---

## Integration Points

### From Record Service

When a record is created/updated/deleted, the Record Service calls:

```java
// BEFORE operation
Map<String, Object> modifiedRecord = ruleExecutor.executeRules(
    tableName,                  // "Incident"
    TriggerType.BEFORE_INSERT,  // or BEFORE_UPDATE, etc.
    recordFields,               // New values
    previousFields              // Old values (for updates)
);

// Use modifiedRecord for database operation

// AFTER operation
ruleExecutor.executeRules(
    tableName,
    TriggerType.AFTER_INSERT,   // Corresponding AFTER trigger
    recordFields,
    previousFields
);
```

### REST API for Testing Rules

Test rules via:

```bash
POST /api/rules/test
Content-Type: application/json

{
    "tableName": "Incident",
    "triggerType": "BEFORE_INSERT",
    "current": {
        "priority": null,
        "status": "New",
        "impact": "Enterprise"
    },
    "previous": {}
}
```

Response:
```json
{
    "result": {
        "priority": "P1",      // Modified by AutoEscalate rule
        "status": "New",
        "impact": "Enterprise"
    },
    "modified": true
}
```

---

## Common Mistakes

### ❌ Mistake 1: Expecting Per-Field Triggers

```dsl
rule OnlyWhenStatusChanges {
    table Ticket;
    trigger BEFORE_UPDATE;  // ❌ Fires on ANY field change
    when true;
    then { SEND_NOTIFICATION template = "status_changed"; }
}
// Result: Notification even if you only changed description!
```

**Fix:**
```dsl
rule OnlyWhenStatusChanges {
    table Ticket;
    trigger BEFORE_UPDATE;
    when current.status != previous.status;  // ✅ Explicit field check
    then { SEND_NOTIFICATION template = "status_changed"; }
}
```

### ❌ Mistake 2: Modifying Record in AFTER_* Trigger

```dsl
rule FixDataAfter {
    table Ticket;
    trigger AFTER_UPDATE;  // ❌ Too late, already committed
    when current.status == null;
    then { SET_FIELD status = "Open"; }  // Won't be saved!
}
```

**Fix:**
```dsl
rule FixDataBefore {
    table Ticket;
    trigger BEFORE_UPDATE;  // ✅ BEFORE allows modifications
    when current.status == null;
    then { SET_FIELD status = "Open"; }
}
```

### ❌ Mistake 3: Accessing `previous` in INSERT Trigger

```dsl
rule CheckOldValue {
    table Ticket;
    trigger BEFORE_INSERT;
    when previous.priority == "P1";  // ❌ previous is empty!
    then { SET_FIELD escalated = true; }
}
```

**Fix:**
```dsl
rule CheckNewValue {
    table Ticket;
    trigger BEFORE_INSERT;
    when current.priority == "P1";  // ✅ Use current for INSERT
    then { SET_FIELD escalated = true; }
}
```

---

## Visual Summary

```
┌─────────────────────────────────────────────────────────────────────┐
│                    RULE TRIGGER LIFECYCLE                           │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│ 1. DB Operation (INSERT/UPDATE/DELETE)                              │
│    ↓                                                                │
│ 2. BEFORE_* Rule Execution                                          │
│    ├─ Fetch rules by (table, trigger_type)                          │
│    ├─ Evaluate condition for each rule                              │
│    └─ Execute actions (can modify record)                           │
│    ↓                                                                │
│ 3. Database Commit                                                  │
│    ↓                                                                │
│ 4. AFTER_* Rule Execution                                           │
│    ├─ Fetch rules by (table, trigger_type)                          │
│    ├─ Evaluate condition for each rule                              │
│    └─ Execute actions (cannot modify record)                        │
│    ↓                                                                │
│ 5. Response to Client                                               │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Summary Table: When Rules Fire

| Operation | Trigger Type | Can Modify | DB Committed | When It Fires |
|-----------|---------|------------|------------|--------|
| INSERT | BEFORE_INSERT | YES | NO | Before insert |
| INSERT | AFTER_INSERT | NO | YES | After insert |
| UPDATE | BEFORE_UPDATE | YES | NO | Before update |
| UPDATE | AFTER_UPDATE | NO | YES | After update |
| DELETE | BEFORE_DELETE | N/A | NO | Before delete |
| DELETE | AFTER_DELETE | NO | YES | After delete |
| QUERY | ON_QUERY | YES | N/A | Before return |

---

## Code References

### Files Involved:

1. **RuleExecutor** - Main orchestration
   - `/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/engine/RuleExecutor.java`
   - `public Map<String, Object> executeRules(...)`

2. **ConditionEvaluator** - Condition evaluation
   - `/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/engine/ConditionEvaluator.java`
   - MVEL expression compilation and evaluation

3. **ActionEvaluator** - Action execution
   - `/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/engine/ActionEvaluator.java`
   - Executes SET_FIELD, SEND_NOTIFICATION, RUN_SCRIPT, etc.

4. **RuleRegistry** - In-memory cache
   - `/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/engine/RuleRegistry.java`
   - Caches rules by (tenantId, tableName, triggerType)

5. **Rule Model** - Entity definition
   - `/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/model/Rule.java`
   - Defines rule structure and trigger types

6. **RuleContext** - Evaluation context
   - `/itsm-platform/rule-engine-service/src/main/java/com/itsm/rule/domain/model/RuleContext.java`
   - Contains current, previous, tenantId, tableName, triggerType

---

## Conclusion

**Database operation triggers** in this ITSM platform follow a **table-level, trigger-type-based** model:

1. **Matching:** Rules are matched by table name + trigger type (not field-level)
2. **Conditions:** Each rule has a condition that must evaluate to true
3. **Actions:** Only rules with true conditions execute their actions
4. **Timing:** BEFORE_* triggers fire before DB commit (can modify), AFTER_* fire after (cannot modify)
5. **Caching:** Rules are cached in-memory for performance
6. **Ordered:** Rules execute in `executionOrder` sequence

This design allows flexible, declarative business logic without code changes!

