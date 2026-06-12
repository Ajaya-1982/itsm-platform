# ITSM Platform — Complete Architecture Reference

## Table of Contents

1. [Platform Overview](#1-platform-overview)
2. [Service Landscape](#2-service-landscape)
3. [Request Flow](#3-request-flow)
4. [Dynamic Schema Engine](#4-dynamic-schema-engine)
5. [Multi-Tenancy Architecture](#5-multi-tenancy-architecture)
6. [Security Model](#6-security-model)
7. [DSL Architecture](#7-dsl-architecture)
8. [Event Architecture](#8-event-architecture)
9. [State Machine Engine](#9-state-machine-engine)
10. [File Repository Architecture](#10-file-repository-architecture)
11. [AI Integration Architecture](#11-ai-integration-architecture)
12. [Caching Strategy](#12-caching-strategy)
13. [Observability Architecture](#13-observability-architecture)
14. [Deployment Architecture](#14-deployment-architecture)
15. [Data Flow Diagrams](#15-data-flow-diagrams)
16. [MCP Server — AI Assistant Integration](#16-mcp-server--ai-assistant-integration)

---

## 1. Platform Overview

### 1.1 What It Is

A **metadata-driven ITSM platform** — ServiceNow-like in capability, but built as a collection of 30 microservices with a DSL-first philosophy. Every entity (Incident, ChangeRequest, Employee), every workflow state machine, every business rule, every SLA, and every security policy is defined at runtime via a human-readable DSL — **zero code changes, zero restarts**.

### 1.2 Architecture Principles

| Principle | Implementation |
|-----------|---------------|
| **Metadata-Driven** | Tables, columns, and relationships stored in `sys_table`/`sys_column`. DDL executed at runtime via `DynamicDdlExecutor`. No JPA entities for dynamic tables. |
| **DSL-First** | JavaCC parser compiles DSL into AST. Executor materialises definitions by calling platform services. |
| **Hexagonal** | Clean separation: API → Application → Domain → Infrastructure. Every service follows the same structure. |
| **Multi-Tenant by Design** | Every entity extends `TenantAwareEntity`. Tenant resolved from subdomain/JWT/header. `TenantContext` propagated through ThreadLocal, async wrappers, Kafka headers. |
| **Event-Driven** | Kafka for cross-service events. Outbox pattern for transactional consistency. |
| **Plugin SPI** | New capabilities via plugins without core code changes. ServiceLoader + DSL registration. |
| **SOLID** | Single responsibility per class. Sealed interfaces for type safety. Specification pattern for business rules. |

### 1.3 Technology Stack

| Layer | Technology |
|-------|-----------|
| Runtime | Java 21, Spring Boot 3.4.0 |
| Persistence | PostgreSQL 16 — JdbcTemplate for dynamic tables, JPA for system tables, Flyway for migrations |
| Messaging | Apache Kafka — domain events with outbox pattern |
| Cache | Caffeine L1 (sub-ms local) + Redis L2 (cluster-wide invalidation) |
| Workflow | Temporal SDK 1.27 for durable execution, custom SCXML engine for lightweight state machines |
| Search | Elasticsearch 8.16 — per-tenant indices with full-text and facets |
| DSL | JavaCC 7.0.13 — compiled parser with AST, visitor, validator, executor |
| Rules | MVEL 2.5 — compiled expressions with tenant-aware context |
| Security | Spring Security, JJWT 0.12.6, RBAC + ABAC + ACL, row-level DSL→SQL |
| File Storage | Pluggable: Local FS, MinIO (S3-compatible), AWS S3, GCS, Azure Blob |
| AI | Model-agnostic adapters: DeepSeek, Gemma (Ollama), Qwen, Anthropic, OpenAI |
| Integration | Apache Camel 4.8.0 — REST, gRPC, SOAP, Webhook connectors |
| Observability | Micrometer, Prometheus, Grafana, Loki, OpenTelemetry, Zipkin |
| Build | Maven multi-module, Jib (container images) |

---

## 2. Service Landscape

### 2.1 Service Map

```
                          ┌──────────────────────────┐
                          │    GATEWAY SERVICE :8080  │
                          │  Routing · Auth · Rate Lim│
                          └────────────┬─────────────┘
                                       │
          ┌────────────────────────────┼────────────────────────────┐
          │                            │                            │
          ▼                            ▼                            ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│ METADATA :8081  │  │  RECORD :8082   │  │ SECURITY :8090  │
│ Schema + DDL    │  │ Generic CRUD    │  │ RBAC+ABAC+ACL   │
└────────┬────────┘  └────────┬────────┘  └────────┬────────┘
         │                    │                     │
         └────────────────────┼─────────────────────┘
                              │
                ┌─────────────┴──────────────┐
                │       KAFKA EVENT BUS      │
                └─────────────┬──────────────┘
                              │
     ┌────────────────────────┼────────────────────────┐
     │                        │                        │
     ▼                        ▼                        ▼
┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│WORKFLOW  │  │  RULE    │  │ NOTIFY   │  │  AUDIT   │  │SCHEDULER │
│  :8083   │  │  :8084   │  │  :8087   │  │  :8086   │  │  :8092   │
│Statemach │  │MVEL Hooks│  │Email/SMS │  │AuditTrail│  │Cron/Async│
└──────────┘  └──────────┘  └──────────┘  └──────────┘  └──────────┘

┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│ SEARCH   │  │INTEGRATN │  │   CMDB   │  │ APPROVAL │  │   AI     │
│  :8089   │  │  :8088   │  │  :8091   │  │  :8085   │  │  :8093   │
│Elasticse │  │Camel/gRPC│  │CI Graph  │  │Multi-levl│  │DeepSeek..│
└──────────┘  └──────────┘  └──────────┘  └──────────┘  └──────────┘

┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐
│FILE REPO │  │ CATALOG  │  │KNOWLEDGE │  │  RISK    │  │ RELEASE  │
│  :8098   │  │  :8094   │  │  :8095   │  │  :8096   │  │  :8097   │
│Minio/S3  │  │Offerings │  │KB Articles│  │RiskMatrix│  │DeployPlan│
└──────────┘  └──────────┘  └──────────┘  └──────────┘  └──────────┘

Enterprise: IMPROVEMENT :8098  CONTINUITY :8099  AVAILABILITY :8100
            FINANCIAL :8101    SUPPLIER :8102    PORTFOLIO :8103
            GOVERNANCE :8104

┌──────────────────────────────────────────────────────────────────┐
│               INTEGRATION / AI ASSISTANT LAYER                    │
│                                                                  │
│  ┌──────────┐                                                    │
│  │MCP SERVER│ :8095     MCP 2024-11-05 Protocol                  │
│  │Tools/SSE │ ChatGPT • Copilot • Claude • Slack • Gemini       │
│  └──────────┘                                                    │
└──────────────────────────────────────────────────────────────────┘
```

### 2.2 Service Responsibilities

| # | Service | Port | Type | Core Responsibility |
|---|---------|------|------|-------------------|
| M1 | common-kernel | — | Library | BaseEntity, TenantAwareEntity, TenantContext, DSL core, utilities |
| M2 | metadata-service | 8081 | Core | Dynamic schema: sys_table, sys_column, DDL execution, inheritance |
| M3 | record-service | 8082 | Core | Generic CRUD: DynamicRecord, DynamicSqlBuilder, tenant isolation |
| M4 | security-service | 8090 | Core | RBAC+ABAC+ACL, JWT auth, row-level security, tenant provisioning |
| M5 | audit-service | 8086 | Core | Event-sourced audit trail: who, when, what, before, after |
| M6 | workflow-service | 8083 | Core | State machines, human tasks, Temporal integration |
| M7 | rule-engine-service | 8084 | Core | BEFORE/AFTER triggers, MVEL conditions, SET_FIELD actions |
| M8 | notification-service | 8087 | Core | Email, SMS, in-app, webhook — per-tenant providers |
| M9 | scheduler-service | 8092 | Core | Dynamic cron, 7 execution modes, tenant quotas, backpressure |
| M10 | search-service | 8089 | Extension | Elasticsearch full-text, facets, per-tenant indices |
| M11 | integration-service | 8088 | Extension | Apache Camel, REST/gRPC/SOAP, per-tenant credentials |
| M12 | cmdb-service | 8091 | Extension | Configuration items, relationships, graph traversal, baselines |
| M13 | approval-service | 8085 | Extension | Multi-level approvals, Temporal signals |
| M14 | ai-service | 8093 | Extension | Model-agnostic AI: DeepSeek/Gemma/Qwen/Anthropic/OpenAI |
| M15 | DSL Parser | — | Extension | JavaCC grammar, AST, validator, executor (in common-kernel) |
| M27 | file-repository-service | 8098 | Extension | File storage, versioning, attachments, Tika text extraction |
| M16 | service-catalog-service | 8094 | Practice | Service catalog, offerings, fulfillment routing |
| M17 | knowledge-service | 8095 | Practice | KB articles, lifecycle, PUBLIC/INTERNAL visibility |
| M18 | risk-service | 8096 | Practice | Risk register, auto-calculated risk levels |
| M19 | release-service | 8097 | Practice | Release management, packages, deployment plans |
| M20 | improvement-service | 8098 | Practice | CSI register, ROI calculation |
| M21 | continuity-service | 8099 | Enterprise | BCP/DR plans, RTO/RPO |
| M22 | availability-service | 8100 | Enterprise | MTTF/MTTR, capacity forecasting |
| M23 | financial-service | 8101 | Enterprise | Budgeting, cost models, chargeback |
| M24 | supplier-service | 8102 | Enterprise | Supplier lifecycle, contracts, scorecards |
| M25 | portfolio-service | 8103 | Enterprise | Service portfolio, pipeline tracking |
| M26 | governance-service | 8104 | Enterprise | Policy framework, compliance |
| MCP | mcp-server | 8095 | Integration | MCP protocol server: AI assistant tools (incidents, approvals, workflows) |

### 2.3 Service Dependencies

```
common-kernel ──────────────────────────────────────────────────────────────
    │
    ├── metadata-service ──────────────────────────────────────────────────
    │       │
    │       ├── record-service ───────────────────────────────────────────
    │       │       │
    │       │       ├── workflow-service ─────────────────────────────────
    │       │       │       │
    │       │       │       ├── approval-service ─────────────────────────
    │       │       │       │
    │       │       │       └── notification-service (via Kafka events)
    │       │       │
    │       │       ├── rule-engine-service ──────────────────────────────
    │       │       │
    │       │       └── search-service ───────────────────────────────────
    │       │
    │       └── cmdb-service ─────────────────────────────────────────────
    │
    ├── security-service ──────────────────────────────────────────────────
    │       │
    │       └── (all services via JWT validation)
    │
    ├── audit-service (listens to Kafka events from record-service) ─────────
    │
    ├── scheduler-service ──────────────────────────────────────────────────
    │
    ├── integration-service ────────────────────────────────────────────────
    │
    ├── ai-service ─────────────────────────────────────────────────────────
    │
    └── file-repository-service ────────────────────────────────────────────

    └── mcp-server ─────────────────────────────────────────────────────────
          │
          ├── metadata-service (list tables, create entities)
          ├── record-service (create incidents, query records)
          ├── workflow-service (approvals, tasks, transitions)
          ├── search-service (knowledge base search)
          └── file-repository-service (file uploads)
```

---

## 3. Request Flow

### 3.1 Tenant-Scoped Request Lifecycle

```
Client Request
    │
    ▼
┌──────────────────────────────────────────────────────────────┐
│  GATEWAY (:8080)                                              │
│  - Extract tenant from subdomain / JWT / header               │
│  - Inject X-Request-Id header                                 │
│  - Rate limit per tenant                                      │
└──────────────────────────┬───────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────┐
│  TenantResolutionFilter (common-kernel)                        │
│  - Parse subdomain: acme-corp.platform.com → "acme-corp"      │
│  - Parse JWT claim: { "tenant_id": "acme-corp" }              │
│  - Parse header: X-Tenant-Id: acme-corp                       │
│  - Fallback: "default"                                        │
│  - Set TenantContext.set("acme-corp")                         │
│  - Set MDC: tenant_id = "acme-corp"                           │
└──────────────────────────┬───────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────┐
│  JwtAuthenticationFilter (security-service)                    │
│  - Extract Bearer token from Authorization header             │
│  - Validate JWT signature + expiry                            │
│  - Extract SecurityContext: roles, groups, permissions        │
│  - Install into SecurityContextHolder                          │
└──────────────────────────┬───────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────┐
│  TenantInterceptor                                            │
│  - Verify @TenantScoped controllers have active context       │
│  - Verify @CrossTenant controllers have PLATFORM_ADMIN role  │
│  - Propagate tenant_id to downstream HTTP/gRPC headers       │
└──────────────────────────┬───────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────┐
│  Controller / Service Layer                                   │
│  - TenantContext.getRequired() → "acme-corp"                  │
│  - All JPA queries: .setParameter("tenant", tenantId)        │
│  - All JdbcTemplate queries: WHERE tenant_id = ?             │
│  - All cache keys: "acme-corp:metadata:table:incident"       │
│  - All Kafka events: header tenant_id = "acme-corp"          │
└──────────────────────────────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────┐
│  Finally Block (TenantResolutionFilter)                       │
│  - TenantContext.clear()  ← prevents tenant leakage          │
│  - MDC.remove("tenant_id")                                   │
└──────────────────────────────────────────────────────────────┘
```

### 3.2 Record CRUD Flow (with tenant + rules + workflow + audit)

```
POST /api/table/incident?X-Tenant-Id=acme-corp
    │
    ▼
1. TenantResolutionFilter → TenantContext.set("acme-corp")
    │
    ▼
2. RecordController.create("incident", fields)
    │
    ▼
3. RuleExecutor.executeRules("incident", BEFORE_INSERT, fields, {})
    ├── For each matching rule (tenant "acme-corp" + platform-level):
    │   ├── ConditionEvaluator.evaluate(condition, context)
    │   └── If true → ActionEvaluator.execute(actions, record)
    │       e.g. SET_FIELD priority = "1 - Critical"
    │
    ▼
4. RecordValidator.validate(fields, columns)
    ├── Required fields present?
    ├── Types match?
    ├── Reference values exist?
    └── Uniqueness within tenant?
    │
    ▼
5. DynamicRecordRepository.insert(table, fields)
    ├── Build INSERT INTO incident (tenant_id, col1, col2...) VALUES (?, ?, ?)
    ├── tenant_id = "acme-corp" (from TenantContext)
    ├── Execute via JdbcTemplate
    └── Map ResultSet → DynamicRecord
    │
    ▼
6. Outbox table: INSERT INTO outbox (event_type, payload, tenant_id)
    ├── event_type = "record.created"
    ├── payload = JSON { tableName: "incident", recordId: "...", fields: {...} }
    └── tenant_id = "acme-corp"
    │
    ▼
7. OutboxPoller → publishes to Kafka topic "record.created"
    ├── Kafka header: tenant_id = "acme-corp"
    └── Kafka value: JSON payload
    │
    ▼
8. Downstream consumers (tenant context restored from header):
    ├── AuditKafkaConsumer → AuditService.recordAudit(...)
    │   └── Creates immutable AuditEntry with tenant_id
    ├── SearchIndexSynchronizer → index into "acme-corp_incident"
    └── WorkflowService → startWorkflow("IncidentManagement", recordId, ...)
    │
    ▼
9. Response: 201 Created { sysId: "...", ... }
    │
    ▼
10. TenantResolutionFilter.finally: TenantContext.clear()
```

---

## 4. Dynamic Schema Engine

### 4.1 How Tables Are Created at Runtime

```
┌─────────────────────────────────────────────────────────────────┐
│                  DYNAMIC SCHEMA CREATION                         │
│                                                                  │
│  DSL / API Request                                               │
│  table Incident extends Task {                                   │
│      string category;                                            │
│      choice priority values ("1","2","3");                       │
│      reference assigned_to -> User;                              │
│  }                                                               │
│       │                                                          │
│       ▼                                                          │
│  ┌──────────────────────────────────────────────────────┐       │
│  │ 1. MetadataValidator                                 │       │
│  │    - Table name unique per tenant?                    │       │
│  │    - No circular inheritance?                        │       │
│  │    - Column names valid?                             │       │
│  │    - Reference table exists?                         │       │
│  └────────────────────┬─────────────────────────────────┘       │
│                       ▼                                          │
│  ┌──────────────────────────────────────────────────────┐       │
│  │ 2. Persist Metadata                                  │       │
│  │    INSERT INTO sys_table (sys_id, tenant_id, name,   │       │
│  │      label, super_class) VALUES (...)                 │       │
│  │    INSERT INTO sys_column (sys_id, tenant_id,        │       │
│  │      table_id, name, col_type, ...) VALUES (...)     │       │
│  └────────────────────┬─────────────────────────────────┘       │
│                       ▼                                          │
│  ┌──────────────────────────────────────────────────────┐       │
│  │ 3. DynamicDdlExecutor                                │       │
│  │    CREATE TABLE incident (                            │       │
│  │      sys_id          VARCHAR(32) PRIMARY KEY,         │       │
│  │      tenant_id       VARCHAR(32) NOT NULL,            │       │
│  │      sys_created_on  TIMESTAMPTZ DEFAULT NOW(),       │       │
│  │      sys_created_by  VARCHAR(128),                    │       │
│  │      sys_updated_on  TIMESTAMPTZ DEFAULT NOW(),       │       │
│  │      sys_updated_by  VARCHAR(128),                    │       │
│  │      sys_version     BIGINT DEFAULT 0,                │       │
│  │      category        VARCHAR(255),                    │       │
│  │      priority        VARCHAR(255),                    │       │
│  │      assigned_to     VARCHAR(32)                      │       │
│  │    );                                                 │       │
│  └────────────────────┬─────────────────────────────────┘       │
│                       ▼                                          │
│  ┌──────────────────────────────────────────────────────┐       │
│  │ 4. Create Indexes                                    │       │
│  │    CREATE INDEX idx_incident_category                 │       │
│  │      ON incident(category);                           │       │
│  │    CREATE INDEX idx_incident_tenant ON                │       │
│  │      incident(tenant_id);                             │       │
│  └────────────────────┬─────────────────────────────────┘       │
│                       ▼                                          │
│  ┌──────────────────────────────────────────────────────┐       │
│  │ 5. Cache + Events                                    │       │
│  │    MetadataCache.cacheTableMetadata(...)              │       │
│  │    EventPublisher.tableCreated(...)                   │       │
│  └──────────────────────────────────────────────────────┘       │
│                                                                  │
│  ✓ API immediately available: POST /api/table/Incident           │
└─────────────────────────────────────────────────────────────────┘
```

### 4.2 Table Inheritance

```
Task (abstract)                    Task columns:
├── Incident                       number, short_description,
├── Problem                        description, state, priority,
├── ChangeRequest                  assignment_group, assigned_to
├── ServiceRequest
└── LeaveRequest

Query on "Incident":
  InheritanceResolver.resolveAllColumns("incident")
    → Walk chain: incident → task
    → Collect columns: task columns + incident-specific columns
    → Child columns shadow parent columns by same name

  DynamicSqlBuilder:
    SELECT * FROM incident WHERE ...
    (No UNION — child table has inherited columns in DDL)
```

---

## 5. Multi-Tenancy Architecture

### 5.1 Strategy

**Shared schema with `tenant_id` column** on every user-defined table. Row-level isolation is enforced at the SQL level — every query is wrapped with `WHERE tenant_id = ?`.

### 5.2 Tenant Resolution Chain

| Priority | Source | Example | When Used |
|----------|--------|---------|-----------|
| 1 | Subdomain | `acme-corp.platform.com` | B2B SaaS |
| 2 | JWT claim | `{"tenant_id": "acme-corp"}` | SSO / API tokens |
| 3 | HTTP Header | `X-Tenant-Id: acme-corp` | API calls |
| 4 | Path parameter | `/admin/tenants/{id}/...` | Admin cross-tenant |
| 5 | Default | `"default"` | Single-tenant fallback |

### 5.3 Tenant Context Propagation Matrix

| Layer | Mechanism |
|-------|-----------|
| HTTP Request | `TenantResolutionFilter` extracts tenant, sets `TenantContext` ThreadLocal |
| Controller | `@TenantScoped` annotation triggers `TenantInterceptor` validation |
| JPA Queries | Every repository method appends `.setParameter("tenant", TenantContext.getRequired())` |
| JdbcTemplate | `DynamicSqlBuilder` injects `WHERE tenant_id = ?` as first condition |
| Cache (Caffeine) | Keys prefixed: `{tenantId}:metadata:table:{name}` via `TenantUtils.tenantScopedKey()` |
| Cache (Redis) | Same prefix strategy, with pub/sub invalidation per tenant |
| Kafka Producer | `tenant_id` injected as Kafka message header |
| Kafka Consumer | `TenantContext.set(tenantId)` from header; `finally TenantContext.clear()` |
| Async (@Async) | `TenantContextPropagator.wrap(Runnable)` captures context |
| Virtual Threads | `TenantContextPropagator.wrap(Callable)` for structured concurrency |
| Temporal Workflows | `tenant_id` stored in workflow memo; activities restore context |
| File Storage | Path: `{tenantId}/{yyyy}/{mm}/{dd}/{uuid}_{filename}` |
| Elasticsearch | Index: `{tenantId}_{tableName}` |

### 5.4 Tenant Isolation Guarantees

1. **SQL injection**: All queries include `AND tenant_id = ?` (never from user input)
2. **No tenant leakage**: `TenantContext.clear()` in every `finally` block
3. **Cache isolation**: Caffeine/Redis keys prefixed with `{tenantId}:`
4. **Event isolation**: Kafka consumers restore from header, clear in finally
5. **Search isolation**: Per-tenant Elasticsearch indices
6. **File isolation**: Per-tenant storage paths + access ownership validation
7. **Cross-tenant**: Requires `@CrossTenant` + `@PreAuthorize("PLATFORM_ADMIN")`

---

## 6. Security Model

### 6.1 Decision Flow

```
Request
    │
    ▼
┌────────────────────────────────────────────────────────────┐
│ 1. Tenant boundary check                                    │
│    Does user have access to resource's tenant?              │
│    {tenant_id in JWT} == {resource.tenantId}?              │
│    OR user.accessibleTenants.contains(resource.tenantId)?  │
│    OR user.isPlatformAdmin?                                 │
│    → NO: deny immediately                                   │
└────────────────────┬───────────────────────────────────────┘
                     │ YES
                     ▼
┌────────────────────────────────────────────────────────────┐
│ 2. Explicit DENY check (always wins)                        │
│    - ACL entry with effect=DENY?                            │
│    - ABAC policy with effect=DENY that matches?             │
│    → YES: deny                                              │
└────────────────────┬───────────────────────────────────────┘
                     │ NO DENY
                     ▼
┌────────────────────────────────────────────────────────────┐
│ 3. Permission check                                         │
│    Does user.roles ∩ role.permissions contain               │
│      "READ:Incident" or "WRITE:Incident"?                   │
│    → YES: allow                                              │
└────────────────────┬───────────────────────────────────────┘
                     │ NO MATCHING PERMISSION
                     ▼
┌────────────────────────────────────────────────────────────┐
│ 4. Role hierarchy check                                     │
│    Do any of the user's roles contain (transitively) the   │
│    required permission?                                     │
│    RoleHierarchyEvaluator: flatten parent → contained role │
│    → YES: allow                                              │
└────────────────────┬───────────────────────────────────────┘
                     │ NO MATCHING ROLE
                     ▼
┌────────────────────────────────────────────────────────────┐
│ 5. ABAC ALLOW policy check                                  │
│    PolicyEvaluator: compile MVEL → evaluate against         │
│      {user, tenantId, operation, resourceType, env}        │
│    → YES: allow                                              │
└────────────────────┬───────────────────────────────────────┘
                     │
                     ▼
                DENY (default)
```

### 6.2 JWT Token Structure

```json
{
  "sub": "john.doe",
  "iss": "itsm-platform",
  "iat": 1718100000,
  "exp": 1718186400,
  "jti": "uuid-token-id",
  "tenant_id": "acme-corp",
  "tenants": ["acme-corp", "acme-eu"],
  "roles": ["itil", "incident_manager"],
  "groups": ["IT-Support", "Network-Team"],
  "permissions": ["READ:Incident", "WRITE:Incident"],
  "is_platform_admin": false,
  "locale": "en"
}
```

### 6.3 Row-Level Security Translation

```
DSL:
  security EmployeePolicy {
      allow read Incident
          where assignmentGroup in user.groups
  }

SQL injection (tenant filter prepended):
  SELECT * FROM incident
  WHERE tenant_id = ?                           ← always first
    AND (assignment_group = ANY(?))              ← row-level filter
```

---

## 7. DSL Architecture

### 7.1 Pipeline

```
DSL Source Text
    │
    ▼
┌──────────────────────────────────────────────────────────────────┐
│ Parser (JavaCC or RegexFallback)                                  │
│   Tokenize → Parse → AST (sealed hierarchy of 16 node types)     │
└──────────────────────────┬───────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│ SemanticValidator (AstVisitor)                                    │
│   - No duplicate table/workflow/rule names                        │
│   - Circular inheritance detection                                │
│   - State transitions reference valid states                      │
│   - Reference columns point to existing tables (within tenant)    │
│   - Cross-tenant references flagged                               │
└──────────────────────────┬───────────────────────────────────────┘
                           │
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│ DslExecutor                                                       │
│   for each AST node:                                              │
│     TableDefinition → TableExecutor → POST /api/metadata/tables  │
│     WorkflowDefinition → WorkflowExecutor → POST /api/workflows  │
│     RuleDefinition → RuleExecutor → POST /api/rules              │
│     SlaDefinition → SlaExecutor → POST /api/sla                  │
│     TenantDefinition → TenantExecutor → POST /api/tenants        │
│     ScheduledJob → JobExecutor → POST /api/schedules             │
└──────────────────────────────────────────────────────────────────┘
```

### 7.2 AST Node Hierarchy

```
AstNode (sealed interface)
├── DslScript                     ← Top-level container
├── TableDefinition               ← table Name { fields... }
├── FieldDefinition               ← type name [modifiers]
├── WorkflowDefinition            ← workflow Name { states, transitions }
├── StateNode                     ← state Name type INITIAL|FINAL|TASK
├── TransitionNode                ← transition From -> To on Event
├── HumanTaskNode                 ← humanTask Name
├── AutomatedTaskNode             ← automatedTask Name
├── RuleDefinition                ← rule Name { ... }
├── SlaDefinition                 ← sla Name { ... }
├── ScheduledJobDefinition        ← scheduledJob Name { ... }
├── ExternalFunctionDefinition    ← externalFunction Name { ... }
├── PluginDefinition              ← plugin Name { ... }
├── SecurityPolicyDefinition      ← security Name { ... }
├── TypeDefinition                ← type Name { fields... }
└── TenantDefinition              ← tenant Name { config, tables... }
```

---

## 8. Event Architecture

### 8.1 Kafka Topics

| Topic | Producer | Consumer(s) | Purpose |
|-------|----------|------------|---------|
| `record.created` | record-service | audit, search, workflow | New record created |
| `record.updated` | record-service | audit, search, workflow | Record modified with diff |
| `record.deleted` | record-service | audit, search | Record deleted |
| `workflow.started` | workflow-service | notification | Workflow instance started |
| `workflow.state.changed` | workflow-service | audit, notification, SLA | Record advanced to new state |
| `task.created` | workflow-service | notification | Human task created |
| `task.completed` | workflow-service | workflow | Human completed task |
| `rule.triggered` | rule-engine-service | audit | Rule condition matched |
| `sla.warning` | workflow-service | notification | SLA 75% elapsed |
| `sla.breached` | workflow-service | notification, escalation | SLA 100% elapsed |
| `notification.requests` | rule-engine, workflow | notification-service | Send notification |
| `metadata.table.created` | metadata-service | search, record | New table created |
| `file.uploaded` | file-repository-service | search | File uploaded (trigger text extraction) |
| `file.attached` | file-repository-service | — | File linked to record |

### 8.2 Outbox Pattern

```
┌─────────────────────────────────────────────────────────────────┐
│                   TRANSACTIONAL OUTBOX                           │
│                                                                  │
│  BEGIN TRANSACTION                                               │
│    INSERT INTO incident (...) ← business data                    │
│    INSERT INTO outbox (                                         │
│      aggregate_id, event_type, payload, tenant_id               │
│    ) VALUES (...)                                               │
│  COMMIT                                                          │
│       │                                                          │
│       ▼ (async, after commit)                                   │
│  ┌──────────────────────────────────────────────────────┐       │
│  │ OutboxPoller (scheduled, e.g. every 100ms)           │       │
│  │   SELECT * FROM outbox ORDER BY created_at LIMIT 50  │       │
│  │   for each row:                                       │       │
│  │     publish to Kafka topic                            │       │
│  │     on Kafka ACK: DELETE FROM outbox WHERE id = ?    │       │
│  └──────────────────────────────────────────────────────┘       │
│                                                                  │
│  Guarantees: at-least-once delivery, no lost events              │
└─────────────────────────────────────────────────────────────────┘
```

---

## 9. State Machine Engine

### 9.1 Execution Model

```
WorkflowDefinition (from DSL / API)
    │
    ▼
StateMachineExecutor.startWorkflow(workflowName, recordId, context)
    │
    ├── Load definition (cached)
    ├── Create WorkflowInstance (status=ACTIVE, currentState=initialState)
    ├── Execute onEntry actions for initial state
    │     ├── createTask("CABApproval", group="CAB")
    │     ├── notify(template="change_submitted")
    │     └── updateRecord(field="state", value="CAB Review")
    └── Return instance
    │
    ▼
StateMachineExecutor.transition(instanceId, event, data)
    │
    ├── Find valid transition: fromState + event + guard passes
    ├── Execute onExit actions for current state
    ├── Execute transition actions
    ├── Update state: currentState = transition.toState
    ├── Append stateHistory entry
    ├── Execute onEntry actions for new state
    └── If new state is FINAL: status = COMPLETED, completedAt = now()
```

### 9.2 Human Task Lifecycle

```
                    ┌──────────┐
                    │   NEW    │
                    └────┬─────┘
                         │
                         ▼
                    ┌──────────┐
           ┌───────│  QUEUED  │◄──────┐
           │       └────┬─────┘       │
           │            │ claim()     │ release()
           │            ▼              │
           │       ┌──────────┐       │
           │       │ CLAIMED  │───────┘
           │       └────┬─────┘
           │            │
           │            ▼
           │       ┌──────────────┐
           │       │ IN_PROGRESS  │
           │       └──────┬───────┘
           │              │ complete(formData)
           │              ▼
           │       ┌──────────┐    ┌──────────┐
           │       │COMPLETED │    │ESCALATED │
           │       └──────────┘    └──────────┘
           │
           │       ┌──────────┐
           └──────→│CANCELLED │
                   └──────────┘
```

---

## 10. File Repository Architecture

### 10.1 Storage Backend Abstraction

```
┌─────────────────────────────────────────────────────────────────┐
│                    STORAGE ROUTER                                │
│                                                                  │
│  StorageBackend interface:                                       │
│    store(stream, path, metadata) → path                          │
│    retrieve(path) → InputStream                                  │
│    delete(path) → boolean                                        │
│    exists(path) → boolean                                        │
│    generatePresignedUrl(path, expiry) → URL                      │
│                                                                  │
│  Implementations:                                                │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐           │
│  │  LocalFS  │ │  MinIO   │ │ AWS S3   │ │GCS/Azure │           │
│  │ (dev)     │ │ (self-h) │ │ (prod)   │ │(enterpr) │           │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘           │
│                                                                  │
│  Per-tenant selection:                                           │
│    StorageRouter.selectBackend(tenantId) → StorageBackend        │
│    acme-corp → S3  (enterprise)                                  │
│    globex-inc → MinIO (self-hosted, EU data residency)           │
│    default → MinIO                                                │
└─────────────────────────────────────────────────────────────────┘
```

### 10.2 File Record → Attachment → Record

```
FileRecord                           ← independent entity
  ├── fileId
  ├── tenantId
  ├── fileName, mimeType, fileSize
  ├── storagePath: acme-corp/2026/06/12/uuid_invoice.pdf
  ├── storageBackend: S3
  ├── checksum: SHA-256
  └── version: 3

AttachmentLink                       ← join table
  ├── fileRecord (→ FileRecord)
  ├── targetTableName: "ServiceRequest"
  ├── targetRecordId: "abc123"
  ├── targetField: "supportingDocs"  ← optional, null = general attachment
  └── sortOrder: 0

ServiceRequest record                ← dynamic table record
  └── GET /api/table/ServiceRequest/abc123/attachments
      → [FileRecord(purchase-order.pdf), FileRecord(manager-approval.pdf)]
```

---

## 11. AI Integration Architecture

### 11.1 Provider Adapter Pattern

```
┌─────────────────────────────────────────────────────────────────┐
│                     AI ROUTER + PROVIDERS                        │
│                                                                  │
│  AiRouter.selectProvider(tenantConfig, strategy, providers)      │
│    Strategy: CHEAPEST_FIRST | BEST_QUALITY | ROUND_ROBIN        │
│             | LEAST_LATENCY                                      │
│    │                                                             │
│    ▼                                                             │
│  Filter by:                                                      │
│    1. Data residency: tenant.aiConfig.dataResidency              │
│    2. Health: provider.isHealthy() (30s health check)            │
│    3. Priority: provider.priority (fallback chain)               │
│    │                                                             │
│    ▼                                                             │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐           │
│  │DeepSeek  │ │  Gemma   │ │  Qwen    │ │Anthropic │           │
│  │Adapter   │ │ Adapter  │ │ Adapter  │ │ Adapter  │           │
│  │(API)     │ │(Ollama)  │ │(vLLM)    │ │(API)     │           │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘           │
│                                                                  │
│  Tenant-level:                                                   │
│    TenantAiConfig.dataResidency = "EU"                           │
│      → Only providers with EU data residency are eligible        │
│    TenantAiConfig.defaultProvider = "ANTHROPIC"                   │
│    TenantAiConfig.maxTokensPerRequest = 4096                     │
│    TenantAiConfig.rateLimitPerMinute = 30                        │
│                                                                  │
│  Semantic cache:                                                 │
│    AiCache → Caffeine, key = {tenantId}:ai:{hash(prompt)}:{model}│
│    Prevents cross-tenant cache poisoning                         │
└─────────────────────────────────────────────────────────────────┘
```

---

## 12. Caching Strategy

### 12.1 Two-Level Cache

```
┌─────────────────────────────────────────────────────────────────┐
│                    CACHE ARCHITECTURE                             │
│                                                                  │
│  L1: Caffeine (per-node, in-memory)                              │
│    - TTL: 10 minutes                                             │
│    - Max entries: 10,000                                         │
│    - Sub-microsecond reads                                       │
│    - Eviction: LRU                                               │
│                                                                  │
│  L2: Redis (cluster-wide)                                        │
│    - TTL: 1 hour                                                 │
│    - Pub/sub invalidation across nodes                           │
│    - Survives node restarts                                      │
│                                                                  │
│  Cache Keys (tenant-prefixed):                                   │
│    {tenantId}:metadata:table:{tableName}                        │
│    {tenantId}:metadata:hierarchy:{tableName}                    │
│    {tenantId}:rule:{tableName}:{triggerType}                    │
│    {tenantId}:ai:{hash(prompt)}:{model}                         │
│    {tenantId}:record:{tableName}:{sysId}                        │
│                                                                  │
│  Invalidation:                                                   │
│    Table create/alter/delete → invalidate metadata table+hierarchy│
│    Rule CRUD → invalidate rule key for that table+trigger         │
│    Tenant deprovision → invalidate ALL keys with tenant prefix    │
└─────────────────────────────────────────────────────────────────┘
```

---

## 13. Observability Architecture

### 13.1 Telemetry Stack

```
┌─────────────────────────────────────────────────────────────────┐
│                   OBSERVABILITY STACK                            │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │               APPLICATIONS (29 services)                  │   │
│  │  Micrometer + OpenTelemetry auto-instrumentation          │   │
│  │  Structured JSON logging with tenant_id + trace_id in MDC │   │
│  └──────────┬──────────────────┬────────────────────────────┘   │
│             │ Metrics          │ Traces / Logs                   │
│             ▼                  ▼                                 │
│  ┌──────────────────┐  ┌──────────────────────┐                 │
│  │   PROMETHEUS     │  │ LOKI + OpenTelemetry │                 │
│  │   - Scrape 15s   │  │ - Structured JSON    │                 │
│  │   - Tenant labels │  │ - Correlation by     │                 │
│  │   - Alert rules   │  │   trace_id + tenant  │                 │
│  └────────┬─────────┘  └──────────┬───────────┘                 │
│           │                       │                              │
│           ▼                       ▼                              │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                      GRAFANA                              │   │
│  │  Dashboards:                                              │   │
│  │    - ITSM Overview (all services)                          │   │
│  │    - Tenant Overview ($tenant filter)                      │   │
│  │    - Tenant Billing (API calls, storage, AI tokens)        │   │
│  │    - SLA Compliance (by tenant, by SLA, by priority)       │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 13.2 Metrics Glossary

| Metric | Tags | Description |
|--------|------|-------------|
| `http_server_requests_count` | tenant, method, uri, status | Request rate per tenant |
| `http_server_requests_seconds` | tenant, method, uri | Latency histogram |
| `scheduler_jobs_success` | tenant, job | Jobs completed |
| `ai_requests` | tenant, provider, model | AI calls per tenant |
| `ai_tokens` | tenant, provider | Token usage per tenant |
| `file_storage_bytes` | tenant | Storage usage per tenant |
| `integration_executions` | tenant, integration, status | Integration call outcome |
| `sla_fulfilled` | tenant, sla_name | SLAs met [counter] |
| `sla_breached` | tenant, sla_name | SLAs breached [counter] |
| `sla_resolution_seconds` | tenant, priority | Resolution time histogram |

---

## 14. Deployment Architecture

### 14.1 Docker Compose (Development)

```
┌─────────────────────────────────────────────────────────────────┐
│                    DOCKER COMPOSE (docker-compose.yml)           │
│                                                                  │
│  Infrastructure:                                                 │
│    postgres:16    redis:7    kafka+zookeeper    temporal         │
│    elasticsearch  loki       prometheus          grafana         │
│    zipkin         minio                                           │
│                                                                  │
│  30 microservices + MCP server (each with):                       │
│    - Build context from local Dockerfile / Jib                   │
│    - Health check endpoint: /actuator/health/liveness            │
│    - Environment: TENANT_RESOLUTION_MODE, DB_HOST, KAFKA_BS,...  │
│    - Resource limits: CPU 250m-500m, Memory 512Mi-1Gi            │
│    - Depends_on with condition: service_healthy                  │
│                                                                  │
│  Multi-tenant test setup: docker-compose.tenants.yml             │
│    - 3 pre-provisioned tenants available on startup              │
│    - Per-tenant MinIO buckets for file isolation                 │
└─────────────────────────────────────────────────────────────────┘
```

### 14.2 Kubernetes (Production)

```
┌─────────────────────────────────────────────────────────────────┐
│                    KUBERNETES (k8s/)                             │
│                                                                  │
│  Namespace: itsm-platform                                        │
│                                                                  │
│  Config:                                                         │
│    configmap.yaml    - All shared environment variables          │
│    secrets.yaml      - DB passwords, JWT secret, API keys       │
│                                                                  │
│  Networking:                                                     │
│    ingress.yaml      - *.itsm-platform.com → gateway-service     │
│    network-policy.yaml - Tenant namespace isolation              │
│    service-mesh.yaml - Optional Istio/Linkerd                   │
│                                                                  │
│  Per-service pattern:                                            │
│    metadata-service.yaml:                                        │
│      Deployment (replicas: 2, HPA min 2 max 8, CPU 70%)         │
│      Service (ClusterIP, port 8081)                              │
│      Liveness: /actuator/health/liveness                         │
│      Readiness: /actuator/health/readiness                       │
│                                                                  │
│  StatefulSets: postgres, kafka, elasticsearch, minio             │
│                                                                  │
│  Jobs:                                                           │
│    tenant-provisioning-job.yaml  - Provision default tenants     │
│    tenant-cleanup-cronjob.yaml   - Purge deprovisioned data      │
│                                                                  │
│  Storage:                                                        │
│    pvc-file-repo.yaml - 100Gi ReadWriteMany for file repository  │
│    resource-quota.yaml - Per-tenant resource limits              │
└─────────────────────────────────────────────────────────────────┘
```

---

## 15. Data Flow Diagrams

### 15.1 Incident Management Flow

```
User reports incident
    │
    ▼
POST /api/table/Incident
    │
    ▼
Record Service → RuleExecutor(BEFORE_INSERT) → Validate → INSERT
    │
    ├──→ Outbox → Kafka "record.created"
    │       ├──→ Audit Service: record immutable audit entry
    │       ├──→ Search Service: index into acme-corp_incident
    │       └──→ Workflow Service: startWorkflow("IncidentManagement")
    │
    ▼
Workflow: New ──[Start]──→ In Progress ──[Resolve]──→ Resolved
    │               │                                    
    │       createTask("Investigate", group="IT-Support")
    │               │
    │       IT agent claims task, fills form, completes
    │               │
    │               ▼
    │       Transition("Resolve") → Resolved state
    │               │
    │       notify(assignee, "incident_resolved")
    │
    ▼
SLA Tracking:
    SLA: "P1 resolve within 1 hour"
    Timer started at INSERT
    Warning at 45 min → notify(assignee)
    Breach at 60 min → escalate(group="IT-Managers")
```

### 15.2 Change Management with CAB Approval Flow

```
Change Request created
    │
    ▼
Workflow: New → Pending Review → CAB Review (TASK) → Scheduled → Deployed
                      │                 │
             guard: risk != "High"      │
                      │                 │
                      ▼                 ▼
                  Rejected      createTask("CABApproval", group="CAB")
                                        │
                               CAB member claims task
                               Fills form: { decision: "Approve",
                                             conditions: "Must test in staging" }
                               Completes task
                                        │
                                        ▼
                               Transition("CABApprove") → Scheduled
                                        │
                               notify(assignee, "change_scheduled")
                                        │
                                        ▼
                               Engineer deploys → Transition("Deploy") → Deployed
                                        │
                               notify(assignee, "change_deployed")
                               updateRecord(change_request, state="Deployed")
                               SLA fulfilled
```

---

## 16. MCP Server — AI Assistant Integration

### 16.1 Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                    MCP SERVER (:8095)                            │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                TRANSPORT LAYER                             │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐    │   │
│  │  │ HTTP + SSE   │  │   Stdio      │  │  WebSocket   │    │   │
│  │  │ (ChatGPT,    │  │ (Claude      │  │ (Slack RTM,  │    │   │
│  │  │  Copilot)    │  │  Desktop)    │  │  custom)     │    │   │
│  │  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘    │   │
│  │         └─────────────────┼─────────────────┘             │   │
│  └───────────────────────────┼───────────────────────────────┘   │
│                              │                                    │
│  ┌───────────────────────────▼───────────────────────────────┐   │
│  │              MCP PROTOCOL HANDLER                          │   │
│  │  initialize → tools/list → tools/call                     │   │
│  │  resources/list → resources/read                          │   │
│  └───────────────────────────┬───────────────────────────────┘   │
│                              │                                    │
│  ┌───────────────────────────▼───────────────────────────────┐   │
│  │                  13 TOOLS                                  │   │
│  │  create_incident    create_change_request    approve_reject│   │
│  │  get_my_tasks       claim_task              complete_task │   │
│  │  query_records      list_tables             search_knowledge│  │
│  │  get_workflow_status transition_workflow    upload_file   │   │
│  │  create_table                                              │   │
│  └───────────────────────────┬───────────────────────────────┘   │
│                              │                                    │
│  ┌───────────────────────────▼───────────────────────────────┐   │
│  │              PLATFORM SERVICE CLIENTS                       │   │
│  │  metadata-service  record-service  workflow-service        │   │
│  │  search-service    file-repository-service                 │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

### 16.2 Protocol Flow

```
AI Assistant (ChatGPT / Copilot / Claude)
    │
    │ 1. initialize
    ▼
    {"method":"initialize","params":{"protocolVersion":"2024-11-05"}}
    │
    ▼
    {"result":{"serverInfo":{"name":"ITSM Platform MCP"},"capabilities":{...}}}
    │
    │ 2. tools/list
    ▼
    {"method":"tools/list"}
    │
    ▼
    {"result":{"tools":[{name:"create_incident",description:"...",inputSchema:{...}}, ...]}}
    │
    │ 3. tools/call
    ▼
    {"method":"tools/call","params":{"name":"create_incident","arguments":{...}}}
    │
    ▼
    {"result":{"content":[{"type":"text","text":"{\"sysId\":\"...\",\"number\":\"INC00042\"}"}]}}
```

### 16.3 Supported AI Platforms

| Platform | Transport | Auth | Setup |
|----------|-----------|------|-------|
| **ChatGPT** | HTTP SSE | Bearer API key | Plugin manifest in `mcp-server/docs/` |
| **GitHub Copilot** | Stdio | API key in env | VS Code `.copilot/mcp.json` |
| **Claude Desktop** | Stdio | API key in env | Claude config `mcp_servers` |
| **Slack** | HTTP + Socket | Bot token | Slash commands + interactive |
| **Any MCP Client** | HTTP / Stdio | API key / JWT | Standard MCP 2024-11-05 |

### 16.4 Authentication

```
Request with API key:
  Authorization: Bearer mcp-itsm-mcp-key-change-me

Request with JWT:
  Authorization: Bearer eyJhbGciOi...

Request with tenant context:
  X-Tenant-Id: acme-corp

All operations are tenant-scoped — the MCP server sets TenantContext
from the header before delegating to platform services.
```

---

## Appendix A: Port Reference

| Port | Service |
|------|---------|
| 8080 | gateway-service |
| 8081 | metadata-service |
| 8082 | record-service |
| 8083 | workflow-service |
| 8084 | rule-engine-service |
| 8085 | approval-service |
| 8086 | audit-service |
| 8087 | notification-service |
| 8088 | integration-service |
| 8089 | search-service |
| 8090 | security-service |
| 8091 | cmdb-service |
| 8092 | scheduler-service |
| 8093 | ai-service |
| 8094 | service-catalog-service |
| 8095 | knowledge-service |
| 8096 | risk-service |
| 8097 | release-service |
| 8098 | improvement-service, file-repository-service |
| 8099 | continuity-service |
| 8100 | availability-service |
| 8101 | financial-service |
| 8102 | supplier-service |
| 8103 | portfolio-service |
| 8104 | governance-service |
| 8095 | mcp-server |

## Appendix B: Glossary

| Term | Definition |
|------|-----------|
| **Dynamic Table** | A PostgreSQL table created at runtime from `sys_table`/`sys_column` metadata |
| **TenantAwareEntity** | Base class adding `tenant_id` column; all tenant-scoped data extends this |
| **TenantContext** | ThreadLocal<String> holding the current tenant; set by filter, read by all layers |
| **DSL** | Domain-Specific Language; Java-like syntax for defining tables, workflows, rules |
| **AST** | Abstract Syntax Tree; the parsed representation of DSL source |
| **Outbox** | Pattern: write events to DB table in same transaction as data; async publisher reads from outbox |
| **StateMachine** | State Chart ; the conceptual model for the workflow state machine engine |
| **CAB** | Change Advisory Board; the approval body for change requests |
| **CI** | Configuration Item; any component in the CMDB |
| **CSI** | Continual Service Improvement; ITIL 4 practice for systematic improvement |
| **MSP** | Managed Service Provider; platform admin managing multiple tenants |
