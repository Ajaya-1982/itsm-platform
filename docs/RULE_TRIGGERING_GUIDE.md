# Rule Triggering on Field Modifications — Complete Guide

## Quick Answer

**NO** — Rules do NOT automatically trigger on every field modification.

**What Actually Happens:**
1. Rules are matched by **TABLE NAME** + **TRIGGER TYPE** (not individual fields)
2. ALL matching rules are evaluated against the **`when` condition**
3. Only rules whose conditions return `true` are executed
4. You must explicitly check field changes in the `when` clause if needed

---

## Rule Triggering Flow

```
┌─────────────────────────────────────────────────────────────────────┐
│ 1. FIELD MODIFICATION DETECTED                                      │
│    User updates ANY field in a table (e.g., Change.status)          │
│    ↓                                                                │
│    RecordService calls RuleExecutor.executeRules()                  │
└─────────────────────────────────────────────────────────────────────┘
                                ↓
┌─────────────────────────────────────────────────────────────────────┐
│ 2. RULES FETCHED (TABLE + TRIGGER matching)                         │
│    RuleRegistry.getRules(tenantId, tableName, triggerType)          │
│    ↓                                                                │
│    Example: getAllRules WHERE table="Change" AND trigger="BEFORE_UPDATE"
│    Result: [Rule1, Rule2, Rule3, ...] (could be 0 or many)          │
└─────────────────────────────────────────────────────────────────────┘
                                ↓
┌─────────────────────────────────────────────────────────────────────┐
│ 3. CONDITION EVALUATION (per rule)                                  │
│    For EACH rule in the list:                                       │
│                                                                      │
│    ConditionEvaluator.evaluate(rule.when, context)                  │
│    ↓                                                                │
│    if (conditionExpression == true) {                               │
│        executeActions(rule);  ← Only if condition passes            │
│    }                                                                │
└─────────────────────────────────────────────────────────────────────┘
                                ↓
┌─────────────────────────────────────────────────────────────────────┐
│ 4. ACTIONS EXECUTED (only for matching conditions)                  │
│    SET_FIELD, SEND_NOTIFICATION, RUN_SCRIPT, etc.                  │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Matching Rules: Table-Level, Not Field-Level

### Rule Lookup Strategy

```java
// From RuleRegistry.getRules(tenantId, tableName, triggerType)

List<Rule> rules = ruleRepository.findByTableNameAndTriggerTypeAndTenantId(
    tableName,      // ← Matched on TABLE NAME
    triggerType,    // ← Matched on TRIGGER TYPE (BEFORE_UPDATE, AFTER_INSERT, etc.)
    tenantId        // ← Tenant isolation
);

// Result: All rules for this table + trigger combination
// Then they're sorted by executionOrder
```

### Example: Change Table

| Rule Name | Table | Trigger | Condition | Will Execute? |
|-----------|-------|---------|-----------|---------------|
| `AutoAssignChangeNumber` | Change | BEFORE_INSERT | `true` | ✅ On any INSERT |
| `NotifyEmergency` | Change | BEFORE_UPDATE | `type == "Emergency"` | ✅ Only if type is Emergency |
| `ValidateCABReview` | Change | BEFORE_UPDATE | `status == "CAB Review"` | ✅ Only if status changed to CAB |
| `SyncToJira` | Change | AFTER_UPDATE | `true` | ✅ On any UPDATE |
| `AuditLog` | Incident | AFTER_UPDATE | `true` | ❌ Different table, won't match |

**When you UPDATE a Change record with ANY field modification:**
- `AutoAssignChangeNumber` — ❌ Not evaluated (BEFORE_INSERT, not BEFORE_UPDATE)
- `NotifyEmergency` — ✅ Evaluated, executes IF type == "Emergency"
- `ValidateCABReview` — ✅ Evaluated, executes IF status == "CAB Review"
- `SyncToJira` — ✅ Evaluated, always executes
- `AuditLog` — ❌ Different table, skipped entirely

---

## How to Trigger Rules on Specific Field Changes

### Pattern 1: Check Field Condition

```dsl
rule NotifyOnPriorityChange {
    table Incident;
    trigger BEFORE_UPDATE;
    when priority != null && priority != previous.priority;
    then {
        SEND_NOTIFICATION template = "priority_changed";
    }
}
```

**Explanation:**
- Triggers on ANY field change in Incident
- Condition checks: priority exists AND priority is different from previous value
- Only executes if BOTH conditions are true

### Pattern 2: Check Multiple Fields

```dsl
rule SyncToExternalWhenCritical {
    table Change;
    trigger AFTER_UPDATE;
    when (status == "Deployed" || status == "Rolled Back") 
         && (previous.status != "Deployed" && previous.status != "Rolled Back");
    then {
        CALL_API "https://jira.company.com/api/issues/${changeId}/update";
    }
}
```

**When does this execute?**
- ✅ status changed FROM (Draft, Approved) → TO (Deployed, Rolled Back)
- ✅ Any other fields also changed (doesn't matter)
- ❌ status stayed the same (does not execute)

### Pattern 3: Detect Field-Specific Change

```dsl
rule OnlyOnAssigneeChange {
    table Ticket;
    trigger BEFORE_UPDATE;
    when assignedTo != previous.assignedTo;
    then {
        SET_FIELD lastAssignedAt = date("now");
        SEND_NOTIFICATION template = "reassigned";
    }
}
```

**When does this execute?**
- ✅ `assignedTo` field is modified
- ❌ Any other field is modified (assignedTo stays the same)

### Pattern 4: Check If Field Is Modified at All

```dsl
rule AuditAnyChange {
    table Change;
    trigger AFTER_UPDATE;
    when true;  # ← Executes on ANY field change
    then {
        CALL_API "https://audit.internal/log" {
            method = "POST";
            body = "{ changeId: ${changeId}, changedFields: [...] }";
        }
    }
}
```

**When does this execute?**
- ✅ ANY field in Change table is modified
- Schema: `when true` means "always execute for this trigger"

---

## Context Variables Available in Conditions

When evaluating rule conditions, you have access to:

```java
RuleContext {
    String tenantId;           // Current tenant
    String tableName;          // Table being modified
    String triggerType;        // BEFORE_INSERT, AFTER_UPDATE, etc.
    Map<String, Object> current;   // ← Current values
    Map<String, Object> previous;  // ← Previous values (updates only)
}
```

### Usage in Conditions

```dsl
// Access current values
when current.status == "Approved"

// Access previous values (BEFORE_UPDATE, AFTER_UPDATE)
when previous.status != current.status

// Compare
when current.priority > previous.priority

// Null checks
when current.assignedTo == null && previous.assignedTo != null

// Complex logic
when (current.type == "Emergency" && current.status == "Active")
  || (previous.priority == "P1" && current.priority == "P2")
```

---

## Trigger Types and Field Modifications

### BEFORE_INSERT
- Fires BEFORE record is inserted
- `previous` is empty/null
- Use: Set defaults, validate inputs, auto-generate values
- Can modify fields before insert

```dsl
rule DefaultPriority {
    table Ticket;
    trigger BEFORE_INSERT;
    when current.priority == null;
    then {
        SET_FIELD priority = "Medium";
    }
}
```

### BEFORE_UPDATE
- Fires BEFORE record is updated
- `current` = new values, `previous` = old values
- Use: Validate changes, enforce business rules
- Can modify fields before update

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

### AFTER_INSERT
- Fires AFTER record is inserted
- `current` = inserted values
- Use: Trigger notifications, create related records
- Cannot modify the inserted record

```dsl
rule NotifyOnNewIncident {
    table Incident;
    trigger AFTER_INSERT;
    when true;
    then {
        SEND_NOTIFICATION template = "new_incident";
    }
}
```

### AFTER_UPDATE
- Fires AFTER record is updated
- `current` = new values, `previous` = old values
- Use: Audit trail, cascade updates, notifications
- Cannot modify the updated record

```dsl
rule LogStatusChange {
    table Change;
    trigger AFTER_UPDATE;
    when current.status != previous.status;
    then {
        RUN_SCRIPT """
            createAuditEntry(
                recordId: current.id,
                fromStatus: previous.status,
                toStatus: current.status,
                changedBy: context.userId()
            );
        """;
    }
}
```

### BEFORE_DELETE
- Fires BEFORE record is deleted
- Use: Prevent deletion, check dependencies
- Can block deletion with THROW_ERROR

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
- Fires AFTER record is deleted
- Use: Cleanup, notifications
- Cannot restore deleted record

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
- Fires BEFORE query results returned
- Use: Row-level security, filtering
- Can filter/modify result set

```dsl
rule SecurityFilter {
    table Employee;
    trigger ON_QUERY;
    when !user.hasRole("HR");
    then {
        SET_FIELD salary = null;
    }
}
```

---

## Rule Execution Order and Performance

### Execution Order

Rules are executed in this sequence:

1. **Fetch Rules**: By table name + trigger type (cached)
2. **Sort**: By `executionOrder` column (ascending)
3. **Evaluate**: Each rule's `when` condition in sequence
4. **Execute**: Actions only if condition is true
5. **Stop on Error**: THROW_ERROR blocks further processing (for BEFORE_* triggers)

### Example Execution

```
UPDATE Change SET status = "Deployed" WHERE id = "CHG-123"
           ↓
BEFORE_UPDATE rules for "Change" table:
  1. Rule: "AutoPriority" (executionOrder=1)
     Condition: type == "Emergency" → FALSE, skip actions
  2. Rule: "ValidateStatus" (executionOrder=2)
     Condition: previous.status == null → FALSE, skip actions
  3. Rule: "NotifyApprovers" (executionOrder=3)
     Condition: true → TRUE, execute actions ✅
     
AFTER_UPDATE rules for "Change" table:
  1. Rule: "AuditLog" (executionOrder=1)
     Condition: true → TRUE, execute actions ✅
  2. Rule: "SyncJira" (executionOrder=2)
     Condition: status == "Deployed" → TRUE, execute actions ✅
```

### Performance Tips

- ✅ Rules are **cached** by table + trigger
- ✅ Conditions are evaluated in order (early exit if false)
- ✅ Only matching rules execute actions
- ❌ Avoid complex MVEL scripts in conditions
- ❌ Avoid calling external APIs in BEFORE_* triggers (use AFTER_* instead)
- ✅ Use indexes on commonly-checked fields

---

## Common Mistakes

### ❌ Mistake 1: Expecting Per-Field Triggers

```dsl
rule OnlyWhenStatusChanges {
    table Ticket;
    trigger BEFORE_UPDATE;  // ❌ This fires on ANY field change
    when true;
    then {
        SEND_NOTIFICATION template = "status_changed";
    }
}
// Result: Notification sent even if you only modified description!
```

**Fix:**
```dsl
rule OnlyWhenStatusChanges {
    table Ticket;
    trigger BEFORE_UPDATE;
    when current.status != previous.status;  // ✅ Explicit field check
    then {
        SEND_NOTIFICATION template = "status_changed";
    }
}
```

### ❌ Mistake 2: Accessing `previous` in INSERT Trigger

```dsl
rule CheckOldValue {
    table Ticket;
    trigger BEFORE_INSERT;
    when previous.priority == "P1";  // ❌ previous will be empty!
    then {
        SET_FIELD escalated = true;
    }
}
// Result: Condition always false
```

**Fix:**
```dsl
rule CheckNewValue {
    table Ticket;
    trigger BEFORE_INSERT;
    when current.priority == "P1";  // ✅ Use current for INSERT
    then {
        SET_FIELD escalated = true;
    }
}
```

### ❌ Mistake 3: Modifying Record in AFTER_* Trigger

```dsl
rule FixDataAfter {
    table Ticket;
    trigger AFTER_UPDATE;
    when current.status == null;
    then {
        SET_FIELD status = "Open";  // ❌ Too late, already in DB!
    }
}
// Result: Changes won't be saved (DB transaction already committed)
```

**Fix:**
```dsl
rule FixDataBefore {
    table Ticket;
    trigger BEFORE_UPDATE;  // ✅ BEFORE allows modifications
    when current.status == null;
    then {
        SET_FIELD status = "Open";
    }
}
```

### ❌ Mistake 4: Duplicate Rules with Same Logic

```dsl
rule NotifyOnChange1 {
    table Change;
    trigger BEFORE_UPDATE;
    when true;
    then { SEND_NOTIFICATION template = "change_updated"; }
}

rule NotifyOnChange2 {
    table Change;
    trigger BEFORE_UPDATE;
    when true;
    then { SEND_NOTIFICATION template = "change_updated"; }
}
// ❌ Notification sent twice!
```

**Fix:** Use single rule with `executionOrder` priority

---

## Real-World Examples

### Example 1: Change Management Approval Flow

```dsl
// Auto-assign emergency changes to CAB group
rule AssignEmergencyToCAB {
    table Change;
    trigger BEFORE_INSERT;
    when type == "Emergency";
    then {
        SET_FIELD assignedGroup = "CAB";
        SET_FIELD priority = "1 - Critical";
    }
}

// Validate CAB review when moving to approved
rule ValidateCABReview {
    table Change;
    trigger BEFORE_UPDATE;
    when current.status == "Approved" && previous.status == "CAB Review"
         && reviewedBy == null;
    then {
        THROW_ERROR message = "CAB must review before approval";
    }
}

// Notify stakeholders when deployed
rule NotifyDeployment {
    table Change;
    trigger AFTER_UPDATE;
    when current.status == "Deployed" && previous.status != "Deployed";
    then {
        SEND_NOTIFICATION template = "change_deployed";
        CALL_API "https://jira.com/api/update" {
            method = "PUT";
            body = "{ status: 'Done' }";
        }
    }
}
```

### Example 2: Incident Priority Management

```dsl
// Auto-escalate based on impact
rule AutoEscalate {
    table Incident;
    trigger BEFORE_INSERT, BEFORE_UPDATE;
    when impact == "Enterprise" && (priority == null || priority > 2);
    then {
        SET_FIELD priority = "P1";
        SET_FIELD assignedGroup = "Senior_Support";
    }
}

// Prevent closing critical incidents
rule PreventCloseCritical {
    table Incident;
    trigger BEFORE_UPDATE;
    when current.status == "Closed" && previous.priority == "P1";
    then {
        THROW_ERROR message = "P1 incidents require manager approval to close";
    }
}

// Log all priority changes
rule AuditPriorityChange {
    table Incident;
    trigger AFTER_UPDATE;
    when current.priority != previous.priority;
    then {
        RUN_SCRIPT """
            log_event({
                type: 'PRIORITY_CHANGED',
                incidentId: current.id,
                oldPriority: previous.priority,
                newPriority: current.priority,
                changedBy: getCurrentUser()
            });
        """;
    }
}
```

---

## Summary: Rule Matching Behavior

| Aspect | Behavior | Example |
|--------|----------|---------|
| **Matching** | **TABLE** + **TRIGGER TYPE** | `FindRules(Change, BEFORE_UPDATE)` gets all matching rules |
| **Condition** | **Explicit check** in `when` clause | `when status != previous.status` |
| **Per-Field** | **NOT automatic** | Must check individual fields manually |
| **Context** | **current** + **previous** | Available in UPDATE/DELETE triggers |
| **Order** | **executionOrder** column | Sorted ascending, execute sequentially |
| **Early Exit** | **THROW_ERROR** blocks further rules | Only in BEFORE_* triggers |

---

**Answer: Rules trigger at TABLE + TRIGGER level, not FIELD level. You must explicitly check field changes in the `when` condition.**

