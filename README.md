# ITSM Platform — ServiceNow-like Enterprise ITSM

## Overview

Production-grade, metadata-driven ITSM platform built with **Java 21**, **Spring Boot 3.4**, and a **DSL-first architecture**. Every entity, rule, workflow, SLA, and security policy is defined at runtime via DSL — zero code changes, zero restarts.

The platform covers **29 of 34 ITIL 4 practices** across 29 microservices, with full multi-tenancy support, dynamic schema, state machine workflows, human task queues, and Temporal-backed durable execution.

## Architecture Principles

- **Metadata-Driven** — Tables, columns, relationships stored in system tables. No JPA entities for dynamic tables. DDL executed at runtime.
- **DSL-First** — JavaCC parser compiles human-readable DSL into platform configuration.
- **Multi-Tenant by Design** — Every entity extends `TenantAwareEntity`. Tenant resolved from subdomain/JWT/header. `TenantContext` propagated via ThreadLocal, async wrappers, and Kafka headers.
- **Event-Driven** — Kafka for domain events, outbox pattern for transactional consistency.
- **Hexagonal Architecture** — Clean separation of domain, application, infrastructure, API layers.
- **Plugin SPI** — New capabilities added via plugins without core code changes.

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Runtime | Java 21, Spring Boot 3.4.0 |
| Persistence | PostgreSQL 16, JdbcTemplate (dynamic), JPA (system tables), Flyway |
| Messaging | Apache Kafka (events, outbox) |
| Cache | Redis + Caffeine (two-level: L1 sub-ms local, L2 cluster-wide) |
| Workflow | Temporal SDK 1.27 (durable), Custom SCXML-style (lightweight state machines) |
| Search | Elasticsearch 8.16 |
| DSL | JavaCC (parser), MVEL (condition evaluation), ASM 9.7 |
| Observability | OpenTelemetry, Micrometer, Prometheus, Grafana, Loki, Zipkin |
| Security | Spring Security, JWT (JJWT 0.12.6), RBAC + ABAC + ACL, Row-level security |
| File Storage | MinIO (S3-compatible), Local FS, AWS S3, GCS, Azure Blob |
| AI | Model-agnostic: DeepSeek, Gemma (Ollama), Qwen, Anthropic, OpenAI |
| Integration | Apache Camel 4.8.0 |
| Build | Maven multi-module, Jib (Docker) |

## Module Map — 29 Bounded Contexts (All Implemented)

```
itsm-platform/
├── common-kernel/              # BaseEntity, TenantAwareEntity, DomainEvent, Result,
│                               # TenantContext, DSL parser (JavaCC AST + validator + executor)
├── gateway-service/            # Spring Cloud Gateway: routing, rate limiting, auth
│
├── [CORE PLATFORM]
├── metadata-service/           # sys_table, sys_column, DDL execution, inheritance resolver
├── record-service/             # DynamicRecord, DynamicSqlBuilder, generic CRUD API
├── workflow-service/           # State machine engine, human tasks, Temporal integration
├── rule-engine-service/        # BEFORE/AFTER CRUD hooks, MVEL condition evaluation
├── security-service/           # RBAC, ABAC, ACL, row-level security, JWT auth
├── audit-service/              # Event-sourced audit trail, Kafka consumer, retention
├── notification-service/       # Email, SMS, in-app, webhook — per-tenant providers
├── scheduler-service/          # Dynamic cron, sync/async/batch/fanout/pipeline executors
├── search-service/             # Elasticsearch full-text, facets, per-tenant indices
├── integration-service/        # Apache Camel, REST/gRPC/SOAP/WEBHOOK, per-tenant creds
├── approval-service/           # Multi-level approval workflows (Temporal signals)
├── ai-service/                 # Model-agnostic: DeepSeek, Gemma, Qwen, Anthropic, OpenAI
├── file-repository-service/   # File upload/download, versioning, attachments, Tika extraction
│
├── [ITIL PRACTICES]
├── cmdb-service/               # CIs, relationships, BFS graph traversal, baselines
├── service-catalog-service/    # Service catalog, offerings, fulfillment routing
├── knowledge-service/          # KB articles, lifecycle, feedback, PUBLIC/INTERNAL visibility
├── risk-service/               # Risk register, auto-calculated risk levels (inherent/residual)
├── release-service/            # Release management, packages, deployment plans
├── improvement-service/        # CSI register, ROI calculation, lifecycle
│
├── [ENTERPRISE]
├── continuity-service/         # BCP/DR plans, RTO/RPO, business impact analysis
├── availability-service/       # MTTF/MTTR, capacity forecasting, uptime targets
├── financial-service/          # Budgeting, cost models, chargeback
├── supplier-service/           # Supplier lifecycle, contracts, scorecards
├── portfolio-service/          # Service portfolio, pipeline/business case tracking
├── governance-service/         # Policy framework, compliance auditing
```

## Infrastructure

| Component | Files | Description |
|-----------|-------|-------------|
| Docker Compose | `docker-compose.yml` + `docker-compose.tenants.yml` | 29 services + PostgreSQL, Redis, Kafka, Temporal, Elasticsearch, MinIO, Grafana, Prometheus, Loki, Zipkin |
| Kubernetes | `k8s/` (7 files) | Namespace, ConfigMap, Secrets, Ingress (wildcard subdomain), HPA, PVC, sample deployment |
| Grafana | `grafana/dashboards/` (4 dashboards) | Overview, Tenant Overview, Tenant Billing, SLA Compliance |
| Prometheus | `prometheus/prometheus.yml` | Scrape config with tenant_id relabeling |
| Examples | `examples/` (6 DSL files) | base-platform, multi-tenant-setup, hr-module, itsm-advanced, ai-config, file-repo-config |

## Quick Start

```bash
# 1. Build
mvn clean install -DskipTests

# 2. Start infrastructure
docker-compose up -d postgres redis kafka temporal elasticsearch minio

# 3. Start core services
docker-compose up -d metadata-service record-service workflow-service \
                     security-service rule-engine-service audit-service \
                     notification-service scheduler-service

# 4. Provision a tenant
curl -X POST http://localhost:8080/api/tenants \
  -H "Content-Type: application/json" \
  -d '{"tenantId":"acme-corp","displayName":"Acme Corp","contactEmail":"admin@acme.com"}'

# 5. Deploy base schema for tenant
curl -X POST http://localhost:8081/api/admin/tenants/acme-corp/schema/provision \
  -H "X-Tenant-Id: admin"

# 6. Now you can create records via the dynamic API
curl -X POST http://localhost:8082/api/table/incident \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{"short_description":"Payment gateway 504","priority":"1 - Critical","impact":"Enterprise","urgency":"Critical"}'

# 7. Query records
curl -X POST http://localhost:8082/api/table/incident/query \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{"filters":[{"field":"priority","operator":"EQ","value":"1 - Critical"}]}'
```

## Key Design Decisions

| Decision | Rationale |
|----------|-----------|
| No JPA entities for dynamic tables | Tables created at runtime, JPA requires compile-time entities |
| JdbcTemplate for dynamic CRUD | Full control over SQL generation, no ORM overhead |
| Shared schema with tenant_id column | Row-level isolation, single database, no per-tenant DDL |
| Caffeine L1 + Redis L2 caching | Sub-ms local reads + cluster-wide invalidation |
| JSONB for nested properties | Flexible schema evolution, GIN indexing |
| Temporal for critical workflows | Survives crashes, exactly-once, automatic retry |
| JavaCC for DSL | Proven parser generator, good error messages |
| MVEL for rule conditions | Fast expression compilation, Java-like syntax |
| Outbox pattern | Guaranteed event publication with transactional consistency |
| Storage backends (Local/MinIO/S3/GCS/Azure) | Per-tenant choice: dev uses MinIO, enterprise uses S3 |

## ITIL 4 Coverage — 29 of 34 Practices

| Category | Covered | Modules |
|----------|---------|---------|
| General Management (14) | 13 of 14 | Governance, Improvement, Security, Knowledge, Risk, Financial, Supplier, Portfolio |
| Service Management (17) | 13 of 17 | Incident/Problem/Change/Request/Service Catalog, CMDB, Release, Continuity, Availability, SLA |
| Technical Management (3) | 3 of 3 | Deployment, Infrastructure, Software Development |

See [ITIL4.md](docs/ITIL4.md) for the full coverage map with practice-by-practice details.

## Documentation

| Document | Description |
|----------|-------------|
| [DESIGN.md](docs/DESIGN.md) | Complete architecture reference — all 22 sections |
| [PROMPTS.md](docs/PROMPTS.md) | Module-by-module implementation prompts + multi-tenancy architecture |
| [ITIL4.md](docs/ITIL4.md) | ITIL 4 practice guide with example flows and coverage map |
| [USER_MANUAL.md](docs/USER_MANUAL.md) | Step-by-step guide: create entities, workflows, human tasks, deploy |
| [docs/](docs/) | Full design documents and specifications |

## Status

```
All 29 services implemented in Java.
7 infrastructure config packs (Docker, K8s, Grafana, Prometheus, Examples, Logging).
Full multi-tenancy across every service.
Ready for compilation, testing, and deployment.
```
