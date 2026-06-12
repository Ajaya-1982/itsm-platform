# ITSM Platform — User Manual

## Creating Custom Entities, Workflows, and Human Task Flows

This manual walks through the entire process — from defining a new business object to deploying a workflow with human tasks and working with it day-to-day.

---

## Table of Contents

1. [Concepts (5 min read)](#1-concepts)
2. [Quick Start — Create a "Change Request" Entity (10 min)](#2-quick-start)
3. [Define a Workflow with Human Tasks (15 min)](#3-define-a-workflow)
4. [Deploy to Production (5 min)](#4-deploy)
5. [Use It Day-to-Day (10 min)](#5-use-it)
6. [Advanced: Multi-Tenant Setup](#6-advanced)
7. [Troubleshooting](#7-troubleshooting)

---

## 1. Concepts

Before diving in, understand these five building blocks:

### Entity (Table)
A business object — like "Incident", "LeaveRequest", or "PurchaseOrder".
- Created in the platform without writing Java code
- Fields can be strings, numbers, dates, choices, file attachments, or references to other entities
- Each field has constraints: required, unique, default value, max length, etc.

### Workflow (State Machine)
A flow that moves an entity through states with transitions.
```
New ──[Start Work]──→ In Progress ──[Resolve]──→ Resolved ──[Close]──→ Closed
```
- **States**: the steps (New, In Progress, Resolved, Closed)
- **Transitions**: the arrows (Start Work, Resolve, Close)
- **Guards**: conditions that must be true for a transition (e.g., "only managers can approve")
- **Actions**: side effects when entering/leaving a state (send email, create task, call API)

### Human Task
A to-do item assigned to a person or group.
- Lives in a queue (e.g., "IT-Support Queue")
- Has a lifecycle: Created → Claimed → Completed | Escalated
- Can have form fields the user fills in (approve/reject buttons, text fields, file uploads)

### Rule
Automatic logic that fires before/after create/update/delete.
- "If priority is Critical and impact is Enterprise, set urgency to 1"
- "Check that leave balance is sufficient before allowing a leave request"

### SLA
A time promise — "P1 incidents must be resolved within 1 hour".
- Warning at 75% of time elapsed
- Breach notifications and escalation at 100%

---

## 2. Quick Start — Create a "Change Request" Entity

### Step 2.1: Open the Entity Designer

Go to the platform URL:

```
https://your-tenant.itsm-platform.com/api/swagger-ui.html
```

Or use the REST API directly. We'll use `curl` for clarity — replace `{tenant}` with your tenant ID and `{token}` with your JWT.

### Step 2.2: Create the Table

Define the `ChangeRequest` entity by creating a table:

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/metadata/tables \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "change_request",
    "label": "Change Request",
    "superClass": "task",
    "isAbstract": false,
    "isExtendable": true,
    "displayField": "number",
    "columns": [
      {
        "name": "change_type",
        "label": "Change Type",
        "columnType": "CHOICE",
        "choiceValues": "[\"Normal\",\"Standard\",\"Emergency\"]",
        "isRequired": true,
        "colOrder": 10
      },
      {
        "name": "risk_level",
        "label": "Risk Level",
        "columnType": "CHOICE",
        "choiceValues": "[\"High\",\"Medium\",\"Low\"]",
        "isRequired": true,
        "colOrder": 20
      },
      {
        "name": "justification",
        "label": "Business Justification",
        "columnType": "STRING",
        "maxLength": 2000,
        "isRequired": true,
        "colOrder": 30
      },
      {
        "name": "implementation_plan",
        "label": "Implementation Plan",
        "columnType": "STRING",
        "maxLength": 4000,
        "colOrder": 40
      },
      {
        "name": "rollback_plan",
        "label": "Rollback Plan",
        "columnType": "STRING",
        "maxLength": 4000,
        "colOrder": 50
      },
      {
        "name": "planned_start",
        "label": "Planned Start",
        "columnType": "DATETIME",
        "colOrder": 60
      },
      {
        "name": "planned_end",
        "label": "Planned End",
        "columnType": "DATETIME",
        "colOrder": 70
      }
    ]
  }'
```

**What happens:**
1. The platform inserts a row in `sys_table` for `change_request`
2. Seven columns are inserted in `sys_column`
3. The platform executes `CREATE TABLE change_request (...)` against PostgreSQL
4. System columns are automatically added: `sys_id`, `tenant_id`, `sys_created_on`, `sys_created_by`, `sys_updated_on`, `sys_updated_by`, `sys_version`
5. Columns inherited from `task` parent are available (number, short_description, state, priority, assignment_group, assigned_to)

### Step 2.3: Verify the Entity

```bash
curl -X GET https://{tenant}.itsm-platform.com/api/metadata/tables/change_request \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"
```

Response shows all columns including inherited ones.

### Step 2.4: Create a Record

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/table/change_request \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{
    "short_description": "Deploy new payment gateway v2.1",
    "description": "Upgrade payment gateway from v2.0 to v2.1. Adds Apple Pay support.",
    "priority": "3 - Moderate",
    "change_type": "Normal",
    "risk_level": "Medium",
    "justification": "Apple Pay integration requested by 15 enterprise customers",
    "implementation_plan": "1. Deploy to staging\n2. Run regression tests\n3. Deploy to production in maintenance window",
    "rollback_plan": "Revert payment-gw image to v2.0, restart service",
    "planned_start": "2026-06-20T02:00:00Z",
    "planned_end": "2026-06-20T05:00:00Z",
    "assignment_group": "Infrastructure-Team",
    "assigned_to": "jane.ops"
  }'
```

Response includes the generated `sys_id` (e.g., `"a1b2c3d4e5f6..."`). Save it — you'll need it for the workflow.

---

## 3. Define a Workflow with Human Tasks

### Step 3.1: Understanding the Workflow You'll Build

We'll create a **Change Approval Workflow** for change requests:

```
                    ┌──→ CAB Review ──[Approve]──→ Scheduled ──[Deploy]──→ Deployed
                    │        │                           │
New ──[Submit]──→ Pending Review ──[Manager Approved]────┤
                    │                                     │
                    └──→ Rejected                         └──→ Rolled Back
```

Human tasks at key stages: CAB (Change Advisory Board) approval form, deployment confirmation.

### Step 3.2: Define the Workflow via API

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/workflows \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "ChangeApproval",
    "tableName": "change_request",
    "initialState": "New",
    "isActive": true,
    "states": [
      { "name": "New", "stateType": "INITIAL", "sortOrder": 1 },
      { "name": "Pending Review", "stateType": "NORMAL", "sortOrder": 2 },
      { "name": "CAB Review", "stateType": "TASK", "sortOrder": 3 },
      { "name": "Scheduled", "stateType": "NORMAL", "sortOrder": 4 },
      { "name": "Rejected", "stateType": "FINAL", "sortOrder": 5 },
      { "name": "Deployed", "stateType": "FINAL", "sortOrder": 6 },
      { "name": "Rolled Back", "stateType": "FINAL", "sortOrder": 7 }
    ],
    "transitions": [
      {
        "fromState": "New",
        "toState": "Pending Review",
        "event": "Submit",
        "label": "Submit for Review"
      },
      {
        "fromState": "Pending Review",
        "toState": "CAB Review",
        "event": "ManagerApproved",
        "label": "Approve for CAB",
        "guardExpression": "current.risk_level != \"High\" || user.roles.contains(\"it_director\")"
      },
      {
        "fromState": "Pending Review",
        "toState": "Rejected",
        "event": "Reject",
        "label": "Reject"
      },
      {
        "fromState": "CAB Review",
        "toState": "Scheduled",
        "event": "CABApprove",
        "label": "CAB Approved",
        "guardExpression": "current.change_type == \"Normal\" || current.change_type == \"Standard\""
      },
      {
        "fromState": "CAB Review",
        "toState": "Rejected",
        "event": "CABReject",
        "label": "CAB Rejected"
      },
      {
        "fromState": "Scheduled",
        "toState": "Deployed",
        "event": "Deploy",
        "label": "Mark Deployed"
      },
      {
        "fromState": "Scheduled",
        "toState": "Rolled Back",
        "event": "Rollback",
        "label": "Rollback Deployment"
      }
    ]
  }'
```

**What this creates:**
- A state machine with 7 states, 7 transitions
- Guards: `CAB Review → Scheduled` only for Normal/Standard changes (Emergency uses a different path via a different rule)
- The "CAB Review" state is type `TASK` — entering this state creates a human task

### Step 3.3: Start the Workflow on a Record

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/workflows/ChangeApproval/start \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{
    "recordId": "a1b2c3d4e5f6...",
    "tableName": "change_request",
    "context": { "initiatedBy": "jane.ops" }
  }'
```

The record is now in the "New" state. The workflow instance is `ACTIVE`.

### Step 3.4: Transition the Record

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/workflows/instances/{instanceId}/transition \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{
    "event": "Submit"
  }'
```

The record moves to "Pending Review".

---

## 4. Deploy via DSL File (Alternative to Manual API Calls)

Instead of making individual API calls, you can define everything in a single DSL file and deploy it in one step.

### Step 4.1: Create `change-management.dsl`

```dsl
// ============================================================
// Change Management Module
// ============================================================

table ChangeRequest extends Task {
    choice change_type values ("Normal", "Standard", "Emergency");
    choice risk_level values ("High", "Medium", "Low");
    string justification maxSize 2000;
    string implementation_plan maxSize 4000;
    string rollback_plan maxSize 4000;
    datetime planned_start;
    datetime planned_end;
}

workflow ChangeApprovalWorkflow {
    state New type INITIAL;
    state "Pending Review";
    state "CAB Review" type TASK;
    state Scheduled;
    state Rejected type FINAL;
    state Deployed type FINAL;
    state "Rolled Back" type FINAL;

    transition New -> "Pending Review" on Submit label "Submit for Review";
    transition "Pending Review" -> "CAB Review"
        on ManagerApproved
        guard risk_level != "High" || user.roles.contains("it_director")
        label "Approve for CAB";
    transition "Pending Review" -> Rejected on Reject label "Reject";
    transition "CAB Review" -> Scheduled on CABApprove label "CAB Approved";
    transition "CAB Review" -> Rejected on CABReject label "CAB Rejected";
    transition Scheduled -> Deployed on Deploy label "Mark Deployed";
    transition Scheduled -> "Rolled Back" on Rollback label "Rollback";

    on enter "CAB Review" {
        createTask "CABApproval" {
            assignedTo group("ChangeAdvisoryBoard");
            priority "P2";
            form {
                field approverDecision type choice
                    values ("Approve", "Approve with Conditions", "Reject");
                field approverComments type text required;
                field riskAssessment type choice values ("Low", "Medium", "High");
                field implementationDate type datetime;
            }
        }
    }

    on enter Deployed {
        notify {
            channel "email";
            recipient current.assigned_to.email;
            template "change_deployed";
        }
    }

    on enter Rejected {
        notify {
            channel "email";
            recipient current.assigned_to.email;
            template "change_rejected";
        }
    }
}

rule AutoAssignChangeNumber {
    trigger BEFORE_INSERT on ChangeRequest;
    then {
        SET_FIELD number = "CR-" + year(now()) + "-" + sequence("change_request_number");
    }
}

rule EmergencyChangeNotification {
    trigger AFTER_INSERT on ChangeRequest;
    when current.change_type == "Emergency";
    then {
        CALL_WORKFLOW ChangeApprovalWorkflow start {
            skipTo "CAB Review";  // Emergency bypasses initial review
        };
        SEND_NOTIFICATION template = "emergency_change_notify";
    }
}

sla ChangeApprovalSLA {
    table ChangeRequest;
    condition status != "Deployed" && status != "Rejected" && status != "Rolled Back";
    target {
        Normal: 5 days;
        Standard: 3 days;
        Emergency: 4 hours;
    }
    warning at 75%;
    breach {
        escalateTo group("ChangeManagement");
        notify { channel "email"; recipient group("ITManagers"); }
    }
}
```

### Step 4.2: Deploy the DSL

**Option A — Via API:**

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/dsl/deploy \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: text/plain" \
  -d '{
    "scriptName": "change-management",
    "source": "<paste the entire DSL content>"
  }'
```

**Option B — Via CLI (if you have the dsl-tool):**

```bash
dsl-tool deploy change-management.dsl --tenant acme-corp
```

**Option C — Via the Admin UI:**

Navigate to **System → DSL Scripts → Upload**, select the `.dsl` file, and click **Deploy**.

### Step 4.3: What Happens During Deployment

When you deploy the DSL file, the platform processes it in this order:

| Order | What Happens | Which Service | How Long |
|-------|-------------|---------------|----------|
| 1 | **Validate** the DSL syntax | DSL Parser (JavaCC) | < 1s |
| 2 | **Semantic check**: validate references, check for duplicates | SemanticValidator | < 1s |
| 3 | **Create table** ChangeRequest + columns | Metadata Service | 200ms |
| 4 | **Execute DDL**: `CREATE TABLE` in PostgreSQL | DynamicDdlExecutor | 500ms |
| 5 | **Deploy workflow** ChangeApprovalWorkflow | Workflow Service | 300ms |
| 6 | **Register rules** (AutoAssignChangeNumber, EmergencyChangeNotification) | Rule Engine | 100ms |
| 7 | **Configure SLA** ChangeApprovalSLA | SLA Engine | 100ms |
| 8 | **Create indexes** on indexed columns | IndexManager | 200ms |
| 9 | **Publish event**: module deployed | Event Bus | 10ms |
| | **Total** | | **~1.5s** |

Your change management module is now live.

---

## 5. Use It Day-to-Day

### 5.1 Create a Change Request (End User View)

**Via the UI:**
1. Log in at `https://{tenant}.itsm-platform.com`
2. Go to **Change Management → Create New**
3. Fill in the form:
   - **Short Description**: "Deploy payment gateway v2.1"
   - **Change Type**: Normal
   - **Risk Level**: Medium
   - **Implementation Plan**: paste your plan
   - **Rollback Plan**: paste your rollback steps
4. Click **Submit**

**Via API (automated by scripts):**

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/table/change_request \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{
    "short_description": "Deploy payment gateway v2.1",
    "change_type": "Normal",
    "risk_level": "Medium",
    "justification": "Apple Pay support requested",
    "implementation_plan": "1. Deploy to staging\n2. Test\n3. Deploy to prod",
    "rollback_plan": "Revert to v2.0",
    "planned_start": "2026-06-20T02:00:00Z",
    "planned_end": "2026-06-20T05:00:00Z"
  }'
```

The workflow automatically starts:
```
State: New → Workflow: ChangeApprovalWorkflow → Status: ACTIVE
```

### 5.2 Work Your Task Queue

**As a CAB member**, log in and check your tasks:

**Via UI:**
1. Go to **My Tasks → Queue: ChangeAdvisoryBoard**
2. See unclaimed tasks sorted by priority

**Via API:**

```bash
curl -X GET https://{tenant}.itsm-platform.com/api/workflows/my-tasks?userId=mike.cab \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"
```

### 5.3 Claim and Work a Task

```bash
# 1. Claim the task
curl -X POST https://{tenant}.itsm-platform.com/api/tasks/{taskId}/claim \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{ "userId": "mike.cab" }'

# 2. Complete the task with form data
curl -X POST https://{tenant}.itsm-platform.com/api/tasks/{taskId}/complete \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{
    "approverDecision": "Approve",
    "approverComments": "Looks good. Approved for next maintenance window.",
    "riskAssessment": "Low",
    "implementationDate": "2026-06-20T02:00:00Z"
  }'
```

The task completion triggers the workflow to transition from `CAB Review` → `Scheduled`.

### 5.4 Monitor Workflows

**Via UI:**
- **Workflow Dashboard** shows all active instances with their current state
- **SLA Dashboard** shows approaching deadlines and breaches

**Via API:**

```bash
# Get workflow instance status
curl -X GET https://{tenant}.itsm-platform.com/api/workflows/instances/{instanceId} \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"

# Response:
{
  "currentState": "Scheduled",
  "status": "ACTIVE",
  "stateHistory": [
    { "from": "New", "to": "Pending Review", "at": "2026-06-10T14:32:00Z" },
    { "from": "Pending Review", "to": "CAB Review", "at": "2026-06-10T15:10:00Z" },
    { "from": "CAB Review", "to": "Scheduled", "at": "2026-06-11T09:45:00Z" }
  ]
}
```

### 5.5 Deploy the Change

When the planned maintenance window arrives, the engineer executes:

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/workflows/instances/{instanceId}/transition \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{ "event": "Deploy" }'
```

State changes to `Deployed` (FINAL). The workflow is `COMPLETED`. The assignee gets a notification email.

If deployment fails:

```bash
curl -X POST https://{tenant}.itsm-platform.com/api/workflows/instances/{instanceId}/transition \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}" \
  -H "Content-Type: application/json" \
  -d '{ "event": "Rollback" }'
```

State changes to `Rolled Back` (FINAL). Rollback plan is executed.

### 5.6 Audit Trail

Every state change is automatically audited:

```bash
curl -X GET https://{tenant}.itsm-platform.com/api/audit/change_request/{recordId} \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"
```

Response shows every field change with before/after values, who changed it, and when.

---

## 6. Tenant Isolation (Platform Operator View)

### 6.1 How Tenants See Different Data

When the platform runs in multi-tenant mode, **every** API call is scoped to a tenant:

```
Tenant A (acme-corp):
  POST /api/table/change_request
  → tenant_id = "acme-corp" (injected from TenantContext)
  → Creates table: change_request (with tenant_id column)
  → Rows stored with tenant_id = "acme-corp"

Tenant B (globex-inc):
  POST /api/table/change_request
  → tenant_id = "globex-inc" (injected from TenantContext)
  → Their own change_request table (with their own columns)
  → Totally isolated data
```

### 6.2 Tenant Resolution

When a user logs in, the tenant is automatically resolved:

| Login URL | Tenant | How |
|-----------|--------|-----|
| `https://acme-corp.itsm-platform.com` | acme-corp | Subdomain |
| `https://itsm-platform.com` (with JWT) | From JWT claim | JWT |
| `https://itsm-platform.com` (with header) | From `X-Tenant-Id` header | Header |

### 6.3 Platform Admin Cross-Tenant Access

As a platform admin, you can access any tenant's data:

```bash
curl -X GET https://{tenant}.itsm-platform.com/api/admin/tenants/acme-corp/table/change_request \
  -H "Authorization: Bearer {adminToken}" \
  -H "X-Tenant-Id: acme-corp"
```

---

## 7. Troubleshooting

### "Table not found"

**Cause:** The table doesn't exist in your tenant.
**Fix:**
```bash
# Check existing tables
curl -X GET https://{tenant}.itsm-platform.com/api/metadata/tables \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"
```

If the table is missing, create it using the `/api/metadata/tables` endpoint or deploy the DSL.

### "Workflow not found"

**Cause:** The workflow definition doesn't exist for your tenant.
**Fix:**
```bash
# Verify the workflow exists
curl -X GET https://{tenant}.itsm-platform.com/api/workflows \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"
```

### "Transition not allowed from current state"

**Cause:** The current state of the workflow instance doesn't have a matching transition for the given event.
**Fix:**
```bash
# Check what transitions are available
curl -X GET https://{tenant}.itsm-platform.com/api/workflows/instances/{instanceId}/transitions \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"
```

### "Task cannot be claimed"

**Cause:** The task is already claimed by another user, or the task is not in a claimable state.
**Fix:** Check the task status:
```bash
# Check task status
# It should be QUEUED for claiming
```

### "SLA breach not firing"

**Cause:** The SLA timer wasn't started, or the condition isn't met.
**Fix:** Verify the SLA definition's condition matches the record. Check that the record's status triggers the SLA condition.

### "Rule not executing"

**Cause:** The rule may be inactive, or the trigger condition isn't matching.
**Fix:**
```bash
# List active rules for the table
curl -X GET https://{tenant}.itsm-platform.com/api/rules?table=change_request \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenant}"
```

---

## Appendix: Quick Reference

### Task Lifecycle

```
NEW → QUEUED → CLAIMED → IN_PROGRESS → COMPLETED
                    ↓          ↓
                  ASSIGNED   ESCALATED
                             CANCELLED
```

### API Endpoints Summary

| Purpose | Method | Endpoint | Scope |
|---------|--------|----------|-------|
| Create table | POST | `/api/metadata/tables` | Tenant |
| List tables | GET | `/api/metadata/tables` | Tenant |
| Create record | POST | `/api/table/{tableName}` | Tenant |
| Query records | POST | `/api/table/{tableName}/query` | Tenant |
| Deploy workflow | POST | `/api/workflows` | Tenant |
| Start workflow | POST | `/api/workflows/{name}/start` | Tenant |
| Transition | POST | `/api/workflows/instances/{id}/transition` | Tenant |
| My tasks | GET | `/api/tasks/my?userId={id}` | Tenant |
| Claim task | POST | `/api/tasks/{id}/claim` | Tenant |
| Complete task | POST | `/api/tasks/{id}/complete` | Tenant |
| Register rule | POST | `/api/rules` | Tenant |
| Deploy DSL | POST | `/api/dsl/deploy` | Tenant |
| Audit trail | GET | `/api/audit/{table}/{recordId}` | Tenant |
| Cross-tenant query | GET | `/api/admin/tenants/{tid}/table/{table}` | Platform Admin |

### File Attachments on Records

```
1. Upload file:       POST /api/files/upload (returns fileId)
2. Attach to record:  POST /api/table/{tableName}/{recordId}/attachments
                       { "fileId": "...", "fieldName": "supportingDocs" }
3. List attachments:  GET /api/table/{tableName}/{recordId}/attachments
4. Download file:     GET /api/files/{fileId}
```

### Common DSL Snippets

```
# ── Choice field with values ──
choice status values ("New", "Open", "Closed")

# ── Reference to another table ──
reference assigned_to -> User

# ── File attachment field ──
file supportingDocs maxSize 10MB maxCount 5

# ── Encrypted field ──
string ssn encrypted

# ── Guard on transition ──
guard current.risk_level != "High" || user.roles.contains("admin")

# ── On-enter action: create human task ──
on enter "CAB Review" {
    createTask "CABApproval" {
        assignedTo group("CAB");
    }
}

# ── On-enter action: send notification ──
on enter Deployed {
    notify {
        channel "email";
        recipient current.assigned_to.email;
        template "change_deployed";
    }
}

# ── Rule: set field value ──
rule MyRule {
    trigger BEFORE_INSERT on ChangeRequest;
    then { SET_FIELD status = "New"; }
}

# ── SLA ──
sla MySLA {
    table ChangeRequest;
    target 24 hours;
    warning at 75%;
    breach { escalateTo group("Managers"); }
}
```
