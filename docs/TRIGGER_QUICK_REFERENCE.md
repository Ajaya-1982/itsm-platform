# Database Triggers - Quick Reference

## Flow in 30 Seconds

```
User Updates Record
    ↓
BEFORE_* Rules Execute (can modify record)
    ↓
Database Operation (INSERT/UPDATE/DELETE)
    ↓
AFTER_* Rules Execute (cannot modify, side effects only)
    ↓
Response to User
```

---

## Rule Matching Algorithm

```java
// When a record operation happens:
1. Get trigger type from operation type
   INSERT → BEFORE_INSERT + AFTER_INSERT
   UPDATE → BEFORE_UPDATE + AFTER_UPDATE
   DELETE → BEFORE_DELETE + AFTER_DELETE

2. Query rules:
   SELECT * FROM business_rule
   WHERE table_name = ?
     AND trigger_type = ?
     AND tenant_id = ?
     AND is_active = true
   ORDER BY execution_order ASC

3. For each rule:
   IF condition_expression evaluates to TRUE
   THEN execute actions
   ELSE skip to next rule

4. Return modified record (if BEFORE_*)
```

---

## Rule Components

### Condition Expression
- MVEL syntax
- Access `current`, `previous`, `context`
- Returns true/false
- Examples:
  - `current.status == "Active"`
  - `current.priority > previous.priority`
  - `current.tags.includes("urgent")`

### Actions (Array of JSON Objects)
```json
[
  {
    "type": "SET_FIELD",
    "target": "priority",
    "expression": "P1"
  },
  {
    "type": "SEND_NOTIFICATION",
    "target": "template:priority_changed",
    "configuration": { "channels": ["email"] }
  },
  {
    "type": "THROW_ERROR",
    "expression": "Cannot change status"
  }
]
```

---

## Trigger Types at a Glance

| Trigger | Fires | Can Modify | Previous | Use For |
|---------|-------|-----------|----------|---------|
| **BEFORE_INSERT** | Before INSERT | ✅ | ❌ | Defaults, validation |
| **AFTER_INSERT** | After INSERT | ❌ | ❌ | Notifications, workflows |
| **BEFORE_UPDATE** | Before UPDATE | ✅ | ✅ | State validation, rules |
| **AFTER_UPDATE** | After UPDATE | ❌ | ✅ | Audit, sync, cascade |
| **BEFORE_DELETE** | Before DELETE | N/A | ✅ | Prevent deletion, check deps |
| **AFTER_DELETE** | After DELETE | ❌ | ✅ | Cleanup, archive |
| **ON_QUERY** | Before Result | ✅ | ❌ | Security, masking |

---

## Context Variables

```
current    → Current field values (Map)
previous   → Previous field values (Map, empty for INSERT)
tenantId   → Current tenant
tableName  → Table being modified
triggerType → BEFORE_INSERT, AFTER_UPDATE, etc.
```

**Access fields:**
```
current.fieldName
current.nested.field
current.list[0]
previous.fieldName
```

---

## Action Types

| Type | Effect | BEFORE? | AFTER? | Example |
|------|--------|---------|--------|---------|
| `SET_FIELD` | Set record field | ✅ | ❌ | `SET_FIELD status = "Active"` |
| `SEND_NOTIFICATION` | Send message | ✅ | ✅ | Template-based notification |
| `RUN_SCRIPT` | Execute MVEL | ✅ | ✅ | Custom logic |
| `CALL_API` | HTTP request | ✅ | ✅ | External system sync |
| `CALL_WORKFLOW` | Start workflow | ✅ | ✅ | Trigger approval flow |
| `THROW_ERROR` | Validation error | ✅ | ❌ | Block operation |

---

## Common Patterns

### Pattern 1: Set Default Value
```dsl
rule SetDefaultPriority {
    table Incident;
    trigger BEFORE_INSERT;
    when current.priority == null;
    then SET_FIELD priority = "P3";
}
```

### Pattern 2: Validate State Transition
```dsl
rule ValidateStatusChange {
    table Change;
    trigger BEFORE_UPDATE;
    when current.status == "Closed" && previous.status != "Approved";
    then THROW_ERROR message = "Can only close approved changes";
}
```

### Pattern 3: Send Notification on Change
```dsl
rule NotifyOnPriorityChange {
    table Incident;
    trigger AFTER_UPDATE;
    when current.priority != previous.priority;
    then SEND_NOTIFICATION template = "priority_changed";
}
```

### Pattern 4: Auto-Escalate
```dsl
rule AutoEscalate {
    table Incident;
    trigger BEFORE_INSERT;
    when current.impact == "Enterprise";
    then {
        SET_FIELD priority = "P1";
        SET_FIELD assignedGroup = "Executive-Support";
    }
}
```

### Pattern 5: Field Masking (Security)
```dsl
rule HideConfidentialData {
    table Employee;
    trigger ON_QUERY;
    when !user.hasRole("HR");
    then SET_FIELD salary = null;
}
```

---

## Database Schema

```sql
CREATE TABLE business_rule (
    sys_id VARCHAR(32) PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    table_name VARCHAR(255) NOT NULL,
    trigger_type VARCHAR(20) NOT NULL,      -- BEFORE_INSERT, AFTER_UPDATE, etc.
    execution_order INTEGER NOT NULL,       -- Lower = execute first
    is_active BOOLEAN DEFAULT true,
    condition_expression TEXT,              -- MVEL expression
    actions JSONB,                          -- Array of action objects
    description VARCHAR(1000),
    error_message VARCHAR(500),
    tenant_id VARCHAR(32) NOT NULL,
    
    UNIQUE(tenant_id, table_name, trigger_type, execution_order)
);
```

---

## API Usage

### Test a Rule (before creating in production)
```bash
curl -X POST http://localhost:8084/api/rules/test \
  -H "Content-Type: application/json" \
  -H "X-Tenant-Id: tenant-001" \
  -d '{
    "tableName": "Incident",
    "triggerType": "BEFORE_INSERT",
    "current": {
      "priority": null,
      "impact": "Enterprise",
      "status": "New"
    },
    "previous": {}
  }'
```

### Create a Rule
```bash
curl -X POST http://localhost:8084/api/rules \
  -H "Content-Type: application/json" \
  -H "X-Tenant-Id: tenant-001" \
  -d '{
    "name": "AutoEscalate",
    "tableName": "Incident",
    "triggerType": "BEFORE_INSERT",
    "executionOrder": 1,
    "isActive": true,
    "conditionExpression": "current.impact == \"Enterprise\"",
    "actions": "[{\"type\":\"SET_FIELD\",\"target\":\"priority\",\"expression\":\"P1\"}]"
  }'
```

---

## Performance Tips

✅ **DO:**
- Use index on commonly-checked fields
- Order rules so quick-exit conditions are first
- Cache computed values
- Use AFTER_* for side effects
- Keep conditions simple

❌ **DON'T:**
- Call external APIs in BEFORE_* triggers (slow)
- Use complex regex in MVEL conditions
- Create circular rule dependencies
- Load large datasets in conditions
- Modify unrelated fields in actions

---

## Debugging Triggers

### Enable Debug Logging
```
log.debug("Rule '{}' triggered for {}.{} ({})",
    rule.getName(), tableName, triggerType, tenantId);
log.debug("Rule '{}' condition: {}",
    rule.getName(), conditionMet);
```

### Test Condition in Isolation
```bash
POST /api/rules/test
{
  "tableName": "YourTable",
  "triggerType": "BEFORE_INSERT",
  "current": {...},
  "previous": {}
}
```

### Check Active Rules for Table
```bash
GET /api/rules?tableName=Incident&triggerType=BEFORE_INSERT
```

### Rule Execution Order
1. Fetch rules (cached)
2. Sort by execution_order
3. Evaluate condition
4. Execute actions (if true)
5. Stop on THROW_ERROR

---

## Execution Order Example

```
UPDATE Incident: SET priority = "P1"
       ↓
BEFORE_UPDATE rules for Incident:
       ↓
Rule A (order=1): Check if P2...P5
  Condition: current.priority >= "P2" → FALSE, skip
       ↓
Rule B (order=2): Auto-escalate P1
  Condition: current.priority == "P1" → TRUE, execute ✅
  Action: SET escalated = true
       ↓
Rule C (order=3): Notify managers
  Condition: current.escalated == true → TRUE, execute ✅
  Action: SEND_NOTIFICATION managers
       ↓
Database UPDATE executed
       ↓
AFTER_UPDATE rules execute...
```

---

## Common Issues

| Issue | Cause | Fix |
|-------|-------|-----|
| Rule never executes | Condition always false | Test condition, check logic |
| Field not modified | Using AFTER_* trigger | Use BEFORE_* instead |
| Exception when accessing previous | INSERT trigger | Only UPDATE/DELETE have previous |
| Rule cached, change not reflected | RuleRegistry cache | Restart service or invalidate manually |
| Performance slow | Complex condition | Simplify or move to AFTER_* |
| External API timeout | Calling API in BEFORE_* | Move to AFTER_* trigger |

---

## Key Takeaways

1. **Triggers are TABLE-level**, not field-level → check field changes manually in condition
2. **BEFORE rules modify**, AFTER rules don't → put side effects in AFTER_*
3. **Conditions must be explicit** → `when true` executes always, `when current.status != previous.status` executes only on changes
4. **Execution order matters** → Rules execute in ascending `executionOrder`
5. **Conditions are MVEL** → Full expression language support, not just boolean
6. **Rules are cached** → Performance is good, invalidate when changed

---

**See `TRIGGER_EXECUTION_FLOW.md` for complete detailed flow diagrams.**

