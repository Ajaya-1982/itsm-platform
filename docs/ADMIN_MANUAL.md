# ITSM Platform — Administrator Manual

## Table of Contents

1. [Getting Started](#1-getting-started)
2. [Deployment](#2-deployment)
3. [Tenant Lifecycle Management](#3-tenant-lifecycle-management)
4. [User & Security Administration](#4-user--security-administration)
5. [Schema & DSL Management](#5-schema--dsl-management)
6. [Workflow Administration](#6-workflow-administration)
7. [Monitoring & Observability](#7-monitoring--observability)
8. [Backup & Recovery](#8-backup--recovery)
9. [Scaling & Performance](#9-scaling--performance)
10. [Troubleshooting Guide](#10-troubleshooting-guide)
11. [Security Operations](#11-security-operations)
12. [Maintenance Procedures](#12-maintenance-procedures)
13. [API Reference for Admins](#13-api-reference-for-admins)
14. [CLI Tools](#14-cli-tools)

---

## 1. Getting Started

### 1.1 System Requirements

| Component | Minimum | Recommended |
|-----------|---------|-------------|
| JDK | 21 | 21.0.11+ |
| Maven | 3.9+ | 3.9.9 |
| PostgreSQL | 16 | 16 |
| Redis | 7 | 7.2+ |
| Kafka | 3.6+ | 3.8+ |
| Temporal | 1.22+ | 1.24+ |
| Elasticsearch | 8.x | 8.16 |
| Docker | 24+ | 26+ |
| MinIO | Latest | RELEASE.2024+ |

### 1.2 Initial Setup

```bash
# 1. Clone and build
cd itsm-platform
mvn clean install -DskipTests

# 2. Start infrastructure
docker-compose up -d postgres redis kafka temporal elasticsearch minio

# 3. Wait for health checks
docker-compose ps  # All services should show "healthy"

# 4. Start core services
docker-compose up -d metadata-service record-service security-service \
                     workflow-service rule-engine-service audit-service \
                     notification-service scheduler-service

# 5. Start remaining services
docker-compose up -d

# 6. Verify the platform is healthy
curl http://localhost:8080/actuator/health

# Expected response:
# { "status": "UP", "components": { ... } }
```

### 1.3 Accessing the Platform

| Interface | URL | Auth |
|-----------|-----|------|
| API Gateway (Swagger) | `http://localhost:8080/swagger-ui.html` | JWT Bearer |
| Grafana | `http://localhost:3000` | admin/admin |
| Prometheus | `http://localhost:9090` | — |
| Temporal UI | `http://localhost:8088` | — |
| MinIO Console | `http://localhost:9001` | minioadmin/minioadmin |
| Kafka UI (optional) | `http://localhost:8080/kafka-ui` | — |

---

## 2. Deployment

### 2.1 Docker Compose Deployment

**File:** `docker-compose.yml`

Starting specific services:

```bash
# Infrastructure only
docker-compose up -d postgres redis kafka temporal elasticsearch minio

# All core services
docker-compose up -d metadata-service record-service security-service \
                     workflow-service rule-engine-service audit-service

# Single service
docker-compose up -d --build metadata-service

# View logs for a service
docker-compose logs -f record-service

# Scale a service
docker-compose up -d --scale record-service=3
```

**Environment Variables per Service:**

```bash
# Every service container receives:
TENANT_RESOLUTION_MODE=subdomain
TENANT_HEADER_NAME=X-Tenant-Id
DEFAULT_TENANT_ID=default
TENANT_PROVISIONING_ENABLED=true
PLATFORM_ADMIN_ROLE=PLATFORM_ADMIN
DB_HOST=postgres
DB_PORT=5432
KAFKA_BOOTSTRAP_SERVERS=kafka:9092
REDIS_HOST=redis
```

### 2.2 Multi-Tenant Test Setup

The file `docker-compose.tenants.yml` creates 3 pre-provisioned tenants for local testing:

```bash
docker-compose -f docker-compose.yml -f docker-compose.tenants.yml up -d

# After startup, these tenants are immediately available:
#   acme-corp (English, US timezone)
#   globex-inc (German, EU timezone)
#   contoso-ltd (Japanese, Asia timezone)
```

### 2.3 Kubernetes Deployment

```bash
# Apply all K8s configs
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secrets.yaml
kubectl apply -f k8s/ -R

# Verify deployments
kubectl get pods -n itsm-platform
kubectl get svc -n itsm-platform
kubectl get hpa -n itsm-platform

# Check logs
kubectl logs -f deployment/metadata-service -n itsm-platform

# Scale a service
kubectl scale deployment record-service --replicas=5 -n itsm-platform

# View tenant provisioning status
kubectl logs job/tenant-provisioning -n itsm-platform
```

### 2.4 Health Check Endpoints

```bash
# Per-service health
curl http://localhost:8081/actuator/health  # metadata-service
curl http://localhost:8082/actuator/health  # record-service
# ... (every service on its own port)

# Liveness probe (K8s)
curl http://localhost:8081/actuator/health/liveness

# Readiness probe (K8s)
curl http://localhost:8081/actuator/health/readiness

# Prometheus metrics
curl http://localhost:8081/actuator/prometheus
```

---

## 3. Tenant Lifecycle Management

### 3.1 Create a New Tenant

```bash
# Step 1: Register the tenant
curl -X POST http://localhost:8080/api/tenants \
  -H "Authorization: Bearer {platformAdminToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "acme-corp",
    "displayName": "Acme Corporation",
    "contactEmail": "admin@acme.com",
    "config": {
      "timezone": "America/Chicago",
      "locale": "en",
      "maxUsers": 500,
      "storageLimitMB": 10240,
      "retentionDays": 365
    }
  }'

# Expected response:
# { "tenantId": "acme-corp", "status": "PROVISIONING" }

# Step 2: Provision base schema (creates Task, Incident, Problem, etc.)
curl -X POST http://localhost:8081/api/admin/tenants/acme-corp/schema/provision \
  -H "Authorization: Bearer {platformAdminToken}"

# Expected response:
# [ { "name": "task" }, { "name": "incident" }, { "name": "problem" }, ... ]

# Step 3: Check tenant status
curl http://localhost:8080/api/tenants/acme-corp \
  -H "Authorization: Bearer {platformAdminToken}"

# Status: ACTIVE → tenant ready for use
```

### 3.2 Tenant Provisioning Checklist

| Step | What Happens | Time |
|------|-------------|------|
| Register | INSERT INTO tenant (tenantId, status=PROVISIONING) | < 100ms |
| Schema | Create 5 base tables (Task, Incident, Problem, ChangeRequest, Group) | ~1s |
| Security | Create admin user (admin@tenant) + TENANT_ADMIN role | < 500ms |
| Workflows | Deploy IncidentManagement workflow | < 300ms |
| Notifications | Deploy default notification templates | < 200ms |
| Scheduler | Register daily-cleanup + weekly-report jobs | < 200ms |
| Search | Create Elasticsearch index for the tenant | < 500ms |
| **Total** | **Tenant ready** | **~3 seconds** |

### 3.3 Manage a Tenant

```bash
# List all tenants
curl http://localhost:8080/api/tenants \
  -H "Authorization: Bearer {platformAdminToken}"

# Suspend a tenant (stops all access)
curl -X POST http://localhost:8080/api/tenants/acme-corp/suspend \
  -H "Authorization: Bearer {platformAdminToken}"

# Re-activate a suspended tenant
curl -X POST http://localhost:8080/api/tenants/acme-corp/activate \
  -H "Authorization: Bearer {platformAdminToken}"

# Update tenant config
curl -X PUT http://localhost:8080/api/tenants/acme-corp \
  -H "Authorization: Bearer {platformAdminToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "config": {
      "timezone": "America/New_York",
      "maxUsers": 1000,
      "storageLimitMB": 20480
    }
  }'

# View tenant usage stats
curl http://localhost:8080/api/admin/tenants/acme-corp/usage \
  -H "Authorization: Bearer {platformAdminToken}"
# Response: { "recordCount": 15420, "storageMB": 3400, "activeUsers": 87, "apiCalls24h": 125000 }
```

### 3.4 Deprovision a Tenant

```bash
# Step 1: Suspend the tenant (grace period — no new requests)
curl -X POST http://localhost:8080/api/tenants/acme-corp/suspend \
  -H "Authorization: Bearer {platformAdminToken}"

# Step 2: Export tenant data (before deletion)
curl -X POST http://localhost:8086/api/admin/audit/tenants/acme-corp/export \
  -H "Authorization: Bearer {platformAdminToken}"
# Saves audit trail to cold storage

# Step 3: Deprovision
curl -X POST http://localhost:8080/api/tenants/acme-corp/deprovision \
  -H "Authorization: Bearer {platformAdminToken}" \
  -H "Content-Type: application/json" \
  -d '{"exportData": true, "archiveAudit": true}'

# Step 4: Verify
curl http://localhost:8080/api/tenants/acme-corp \
  -H "Authorization: Bearer {platformAdminToken}"
# Response: { "status": "DELETED", "deprovisionedAt": "2026-06-12T..." }
```

---

## 4. User & Security Administration

### 4.1 Platform Admin Operations

```bash
# Create a platform admin user
curl -X POST http://localhost:8090/api/users \
  -H "Authorization: Bearer {adminToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "super.admin",
    "email": "super@platform.com",
    "password": "SecureP@ss123!"
  }'

# Grant platform admin role
curl -X PUT http://localhost:8090/api/tenant-admin/users/{userId}/roles \
  -H "Authorization: Bearer {adminToken}" \
  -H "Content-Type: application/json" \
  -d '["PLATFORM_ADMIN"]'

# List all users (cross-tenant)
curl http://localhost:8090/api/admin/tenants/acme-corp/users \
  -H "Authorization: Bearer {platformAdminToken}"
```

### 4.2 Role-Based Access Control

```bash
# Create a custom role
curl -X POST http://localhost:8090/api/roles \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "change_manager",
    "description": "Can approve and manage change requests",
    "permissions": ["READ:ChangeRequest", "WRITE:ChangeRequest", "APPROVE:ChangeRequest"]
  }'

# List roles for a tenant
curl http://localhost:8090/api/roles \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp"

# Assign role to user
curl -X PUT http://localhost:8090/api/tenant-admin/users/{userId}/roles \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '["change_manager", "itil"]'
```

### 4.3 Row-Level Security Policies

```bash
# Create a security policy that restricts record visibility
curl -X POST http://localhost:8090/api/policies \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "IncidentAssignmentFilter",
    "effect": "ALLOW",
    "priority": 10,
    "targetTable": "incident",
    "targetOperation": "READ",
    "conditionExpression": "user.groups.contains(current.assignment_group)"
  }'

# Result: Users can only see incidents assigned to their groups
```

---

## 5. Schema & DSL Management

### 5.1 Deploying a DSL File

```bash
# Deploy a complete DSL module (creates tables, workflows, rules, SLAs)
curl -X POST http://localhost:8080/api/dsl/deploy \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: text/plain" \
  --data-binary @examples/base-platform.dsl

# Check what was deployed
curl http://localhost:8081/api/metadata/tables \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp"
```

### 5.2 Managing Tables via API

```bash
# Create a custom table
curl -X POST http://localhost:8081/api/metadata/tables \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "purchase_order",
    "label": "Purchase Order",
    "columns": [
      {
        "name": "po_number", "label": "PO Number",
        "columnType": "STRING", "maxLength": 50, "isRequired": true
      },
      {
        "name": "vendor", "label": "Vendor",
        "columnType": "STRING", "maxLength": 255
      },
      {
        "name": "amount", "label": "Amount",
        "columnType": "DECIMAL", "isRequired": true
      },
      {
        "name": "status", "label": "Status",
        "columnType": "CHOICE",
        "choiceValues": "[\"Draft\",\"Pending\",\"Approved\",\"Rejected\"]"
      }
    ]
  }'

# Add a column to an existing table
curl -X POST http://localhost:8081/api/metadata/tables/purchase_order/columns \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "approved_by", "label": "Approved By",
    "columnType": "REFERENCE", "referenceTable": "user"
  }'
```

### 5.3 Clone Schema Between Tenants

```bash
# Clone all tables from one tenant to another
curl -X POST http://localhost:8081/api/admin/tenants/new-tenant/schema/clone \
  -H "Authorization: Bearer {platformAdminToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "sourceTenant": "acme-corp",
    "targetTenant": "new-tenant",
    "tablesToClone": [],
    "cloneData": false
  }'

# Export a tenant's schema as a snapshot
curl http://localhost:8081/api/admin/tenants/acme-corp/schema/export \
  -H "Authorization: Bearer {platformAdminToken}"
```

---

## 6. Workflow Administration

### 6.1 Managing Workflow Instances

```bash
# List all active workflow instances
curl http://localhost:8083/api/admin/workflows/tenants/acme-corp/instances?status=ACTIVE \
  -H "Authorization: Bearer {platformAdminToken}"

# View a stuck workflow instance
curl http://localhost:8083/api/workflows/instances/{instanceId} \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp"

# Manually transition a stuck instance
curl -X POST http://localhost:8083/api/workflows/instances/{instanceId}/transition \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{"event": "ForceAdvance"}'

# Cancel a workflow
curl -X POST http://localhost:8083/api/workflows/instances/{instanceId}/cancel \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp"
```

### 6.2 Task Queue Management

```bash
# View group queue depth
curl http://localhost:8083/api/tasks/queue/IT-Support \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp"

# Reassign an overdue task
curl -X POST http://localhost:8083/api/tasks/{taskId}/delegate \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp" \
  -H "Content-Type: application/json" \
  -d '{"fromUser": "alice", "toUser": "bob"}'

# Escalate a stagnant task
curl -X POST http://localhost:8083/api/tasks/{taskId}/escalate \
  -H "Authorization: Bearer {tenantAdminToken}" \
  -H "X-Tenant-Id: acme-corp"
```

---

## 7. Monitoring & Observability

### 7.1 Grafana Dashboards

| Dashboard | URL Path | Purpose |
|-----------|----------|---------|
| ITSM Overview | `/d/itsm-overview` | All services: RPS, latency, error rate |
| Tenant Overview | `/d/itsm-tenant-overview` | Per-tenant: requests, users, storage, errors |
| Tenant Billing | `/d/itsm-tenant-billing` | Per-tenant: API calls, storage, AI tokens, jobs |
| SLA Compliance | `/d/itsm-sla-compliance` | SLA fulfillment rate, breaches by type |
| Scheduler Monitoring | `/d/scheduler-monitoring` | Job success rate, latency, queue depth per tenant |

### 7.2 Key Metrics to Watch

```bash
# Request rate per tenant (PromQL)
rate(http_server_requests_count[5m])

# Error rate per tenant
rate(http_server_requests_count{status=~"5.."}[5m]) / rate(http_server_requests_count[5m])

# P99 latency by service
histogram_quantile(0.99, rate(http_server_requests_seconds_bucket[5m]))

# Storage usage per tenant (GB)
file_storage_bytes{tenant="acme-corp"} / 1024 / 1024 / 1024

# Active workflow instances
sum(workflow_instances_active) by (tenant)

# SLA breach rate
rate(sla_breached[1h])

# AI token consumption per tenant
sum by (tenant) (increase(ai_tokens[24h]))
```

### 7.3 Alerting Rules

```yaml
# Critical alerts (trigger immediately)
- Error rate > 5% for any service (5 min window)
- Service health check failing (1 min)
- Kafka consumer lag > 1000 messages
- PostgreSQL connection pool exhaustion

# Warning alerts (trigger after sustained threshold)
- Error rate > 2% for any service (15 min window)
- Disk usage > 80% (file storage)
- Memory usage > 85% (any JVM)
- SLA breach rate > 10%
- Tenant approaching storage quota (> 90%)

# Info alerts
- Tenant provisioned
- Service scaled up/down
- Scheduled cleanup completed
```

### 7.4 Log Queries (Loki)

```bash
# All errors for a tenant (LogQL)
{tenant_id="acme-corp"} |= "ERROR"

# Specific service errors
{service="metadata-service", level="ERROR"}

# Slow requests (> 1 second)
{service="record-service"} | json | duration_ms > 1000

# AI interaction audit (uses AI_AUDIT logger)
{logger="AI_AUDIT", tenant_id="acme-corp"}

# Security events
{logger="com.itsm.security"} |= "AUTH"
```

---

## 8. Backup & Recovery

### 8.1 PostgreSQL Backup

```bash
# Full database backup
pg_dump -h localhost -U itsm_admin -d itsm_platform \
  --format=custom --file=backup_$(date +%Y%m%d).dump

# Restore from backup
pg_restore -h localhost -U itsm_admin -d itsm_platform \
  --clean --if-exists backup_20260612.dump

# Point-in-time recovery (PITR)
# Ensure wal_level = replica in postgresql.conf
# Archive WAL segments to /archive/wal/
# Restore to specific timestamp:
# recovery_target_time = '2026-06-12 14:30:00'
```

### 8.2 Kafka Backup

```bash
# Consumer group offsets are stored in Kafka
# Topic data retention (configurable per topic):
#   log.retention.hours=168 (7 days default)
#   log.retention.bytes=1073741824 (1GB per partition)

# Mirror topics to backup cluster using MirrorMaker 2
# Configure in connect-mirror-maker.properties
```

### 8.3 Tenant Data Export

```bash
# Export all tenant data before deprovisioning
curl -X POST http://localhost:8086/api/admin/audit/tenants/{tenantId}/export \
  -H "Authorization: Bearer {platformAdminToken}"

# Export tenant schema
curl http://localhost:8081/api/admin/tenants/{tenantId}/schema/export \
  -H "Authorization: Bearer {platformAdminToken}"

# Export file attachments for a tenant
# Files are stored at: {tenantId}/{yyyy}/{mm}/{dd}/{uuid}_{filename}
# Copy from MinIO/S3 bucket with tenant prefix
aws s3 sync s3://itsm-files/{tenantId}/ ./tenant-backup/{tenantId}-files/
```

### 8.4 Disaster Recovery Plan

| Scenario | Recovery Procedure | RTO |
|----------|-------------------|-----|
| PostgreSQL failure | Promote replica or restore from backup | < 30 min |
| Kafka failure | Fail over to MirrorMaker backup cluster | < 15 min |
| Redis failure | Restart — data is cache-only, no data loss | < 5 min |
| Single service crash | K8s auto-restarts (liveness probe) | < 1 min |
| Node failure | K8s reschedules pods to healthy node | < 2 min |
| Full region failure | Deploy to DR region, restore DB + Kafka | < 4 hours |
| Accidental data deletion | Point-in-time recovery from PostgreSQL WAL | < 1 hour |
| Tenant deprovisioning mistake | Restore from exported tenant snapshot | < 1 hour |

---

## 9. Scaling & Performance

### 9.1 Service Scaling

```bash
# Docker Compose
docker-compose up -d --scale record-service=5 --scale metadata-service=3

# Kubernetes
kubectl scale deployment record-service --replicas=5 -n itsm-platform
kubectl scale deployment metadata-service --replicas=3 -n itsm-platform

# Check HPA status
kubectl get hpa -n itsm-platform
```

### 9.2 Database Connection Pools

```yaml
# Per-service configuration (application.yml)
spring:
  datasource:
    hikari:
      maximum-pool-size: 20    # Default
      minimum-idle: 5
      idle-timeout: 300000
      connection-timeout: 10000
      max-lifetime: 1800000

# Tune per service based on workload:
#   metadata-service: 10 (read-heavy but cached)
#   record-service:   40 (write-heavy, high throughput)
#   workflow-service: 15 (moderate)
#   audit-service:    20 (write-heavy, async consumers)
```

### 9.3 Cache Tuning

```yaml
# Per-service caffeine configuration
caffeine:
  metadata:
    maximum-size: 10000
    expire-after-write: 10m
  rules:
    maximum-size: 5000
    expire-after-write: 10m
  ai:
    maximum-size: 100000
    expire-after-write: 1h

# Redis configuration
spring:
  data:
    redis:
      timeout: 2000ms
      lettuce:
        pool:
          max-active: 16
          max-idle: 8
          min-idle: 4
```

### 9.4 Kafka Partition Tuning

```bash
# Create topics with appropriate partitions
kafka-topics --create --topic record.created --partitions 12 --replication-factor 3
kafka-topics --create --topic record.updated --partitions 12 --replication-factor 3
kafka-topics --create --topic notification.requests --partitions 6 --replication-factor 3

# Partition key: tenant_id ensures ordered events within a tenant
```

### 9.5 JVM Tuning

```bash
# Per-service JVM args (docker-compose or K8s env)
JAVA_OPTS:
  -Xms512m -Xmx1g                          # Heap
  -XX:+UseZGC                              # Low-latency GC for Java 21
  -XX:MaxGCPauseMillis=50
  -XX:+EnableDynamicAgentLoading           # Suppress agent warnings
  -Dspring.threads.virtual.enabled=true    # Virtual threads
```

---

## 10. Troubleshooting Guide

### 10.1 Common Issues

#### Issue: "Table not found" when creating a record

```bash
# 1. Verify the table exists for this tenant
curl http://localhost:8081/api/metadata/tables/{tableName} \
  -H "X-Tenant-Id: {tenantId}" \
  -H "Authorization: Bearer {token}"

# 2. If not found, the base schema might not have been provisioned
curl -X POST http://localhost:8081/api/admin/tenants/{tenantId}/schema/provision \
  -H "Authorization: Bearer {platformAdminToken}"

# 3. Check if tenant context is being set correctly
curl http://localhost:8081/api/metadata/tables \
  -H "X-Tenant-Id: {tenantId}" \
  -H "Authorization: Bearer {token}"
```

#### Issue: "No tenant context active"

```bash
# This error means TenantContext ThreadLocal is empty.
# Check:
# 1. Is TenantResolutionFilter configured? (should be auto-configured)
# 2. Is the X-Tenant-Id header being sent?
# 3. Is the subdomain correct?

# Quick fix: add the header
curl ... -H "X-Tenant-Id: acme-corp"
```

#### Issue: Workflow stuck in a state

```bash
# 1. Check available transitions
curl http://localhost:8083/api/workflows/instances/{instanceId}/transitions \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenantId}"

# 2. If no transitions available, check why:
#    - Is there a guard condition that isn't met?
#    - Is a human task still pending?

# 3. Force transition (admin only):
curl -X POST .../transition -d '{"event": "ForceAdvance"}'

# 4. Or cancel and restart:
curl -X POST .../cancel
curl -X POST .../start  (creates new instance)
```

#### Issue: High latency on record queries

```bash
# 1. Check if the table has proper indexes
curl http://localhost:8081/api/metadata/tables/{tableName}/indexes \
  -H "X-Tenant-Id: {tenantId}"

# 2. Create missing indexes
curl -X POST http://localhost:8081/api/metadata/tables/{tableName}/indexes \
  -H "Content-Type: application/json" \
  -d '{"columns": "[\"priority\"]", "indexType": "BTREE", "isUnique": false}'

# 3. Check query plan
# Connect to PostgreSQL and run:
# EXPLAIN ANALYZE SELECT * FROM incident WHERE tenant_id='acme-corp' AND priority='1';
```

#### Issue: Kafka consumer lag

```bash
# Check consumer group lag
kafka-consumer-groups --bootstrap-server localhost:9092 \
  --group audit-service --describe

# If lag is high:
# 1. Check consumer logs for errors
# 2. Increase concurrency: scale the service
# 3. Check if consumer is processing slowly (DB issues, network)
```

### 10.2 Diagnostic Endpoints

```bash
# Thread dump
curl http://localhost:8081/actuator/threaddump

# Heap dump
curl http://localhost:8081/actuator/heapdump -o heapdump.hprof

# Environment properties
curl http://localhost:8081/actuator/env

# Configuration properties
curl http://localhost:8081/actuator/configprops

# Caffeine cache stats
curl http://localhost:8081/actuator/metrics/cache*

# Database connection pool
curl http://localhost:8081/actuator/metrics/hikaricp*
```

### 10.3 Dynamic Log Level Changes

```bash
# Set DEBUG for a specific package (no restart needed)
curl -X POST http://localhost:8081/actuator/loggers/com.itsm.record \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "DEBUG"}'

# Debug all requests from a specific user
curl -X POST http://localhost:8081/actuator/loggers/com.itsm.security \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "TRACE"}'

# Debug a specific table
curl -X POST http://localhost:8082/actuator/loggers/com.itsm.record.infrastructure.DynamicSqlBuilder \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "DEBUG"}'

# Reset to INFO
curl -X POST http://localhost:8081/actuator/loggers/com.itsm.record \
  -H "Content-Type: application/json" \
  -d '{"configuredLevel": "INFO"}'

# Log changes take effect immediately. No restart.
# Debug sessions auto-expire after 15 minutes.
```

---

## 11. Security Operations

### 11.1 JWT Key Rotation

```bash
# Generate a new JWT signing key
openssl rand -base64 64

# Update the secret in all services
# Environment variable: JWT_SECRET=new-key
# K8s: kubectl edit secret itsm-secrets -n itsm-platform
# Docker: update docker-compose.yml and restart

# Old tokens remain valid until expiry (default 24h access, 7d refresh)
# New tokens use the new key immediately.
```

### 11.2 Audit Log Review

```bash
# View all changes by a specific user
curl -X POST http://localhost:8086/api/audit/query \
  -H "Authorization: Bearer {platformAdminToken}" \
  -H "X-Tenant-Id: {tenantId}" \
  -H "Content-Type: application/json" \
  -d '{
    "changedBy": "john.doe",
    "fromDate": "2026-06-01T00:00:00Z",
    "toDate": "2026-06-12T00:00:00Z",
    "page": 0,
    "size": 50
  }'

# View audit trail for a specific record
curl http://localhost:8086/api/audit/incident/{recordId} \
  -H "Authorization: Bearer {token}" \
  -H "X-Tenant-Id: {tenantId}"

# Export audit data for compliance
curl -X POST http://localhost:8086/api/audit/export?format=CSV \
  -H "Authorization: Bearer {platformAdminToken}" \
  -H "Content-Type: application/json" \
  -d '{"fromDate":"2026-01-01T00:00:00Z","toDate":"2026-06-12T00:00:00Z"}'
```

### 11.3 Rate Limiting

```bash
# Rate limits are configured per tenant and per API consumer
# Configure via tenant config:

curl -X PUT http://localhost:8080/api/tenants/{tenantId} \
  -H "Authorization: Bearer {platformAdminToken}" \
  -H "Content-Type: application/json" \
  -d '{
    "config": {
      "rateLimits": {
        "requestsPerSecond": 100,
        "requestsPerMinute": 5000,
        "burstSize": 200
      }
    }
  }'
```

---

## 12. Maintenance Procedures

### 12.1 Scheduled Maintenance Windows

```bash
# 1. Announce maintenance window to tenants
#    (via notification service or email)

# 2. Drain traffic from services (K8s)
kubectl drain node-1 --ignore-daemonsets --delete-emptydir-data

# 3. For Docker Compose:
docker-compose stop  # Graceful shutdown (SIGTERM, 30s timeout)

# 4. Perform maintenance (DB migrations, upgrades, etc.)

# 5. Start services
docker-compose up -d
kubectl uncordon node-1

# 6. Verify health
for port in 8081 8082 8083 8084 8085 8086 8087 8088 8089 8090 8091 8092 8093 8094 8095 8096 8097 8098 8099 8100 8101 8102 8103 8104; do
  curl -s http://localhost:$port/actuator/health | grep -q UP && echo "✓ :$port" || echo "✗ :$port"
done
```

### 12.2 Database Maintenance

```bash
# VACUUM ANALYZE (PostgreSQL)
psql -h localhost -U itsm_admin -d itsm_platform \
  -c "VACUUM ANALYZE;"

# Reindex (quarterly)
psql -h localhost -U itsm_admin -d itsm_platform \
  -c "REINDEX DATABASE itsm_platform;"

# Check for bloated tables
psql -h localhost -U itsm_admin -d itsm_platform \
  -c "SELECT schemaname, relname, n_dead_tup, n_live_tup
      FROM pg_stat_user_tables
      WHERE n_dead_tup > 10000
      ORDER BY n_dead_tup DESC;"
```

### 12.3 Cache Management

```bash
# Clear all caches for a tenant (via JMX or actuator)
curl -X POST http://localhost:8081/actuator/caches \
  -H "Content-Type: application/json" \
  -d '{"name": "metadata-cache", "operation": "clear"}' \
  -H "X-Tenant-Id: {tenantId}"

# Or restart Redis to clear L2 cache
# (L1 Caffeine will re-populate from DB)
docker-compose restart redis
```

### 12.4 Version Upgrades

```bash
# 1. Pull latest images
docker-compose pull

# 2. Apply database migrations
mvn flyway:migrate

# 3. Rolling restart (K8s: one pod at a time)
kubectl rollout restart deployment/metadata-service -n itsm-platform

# 4. Verify after each service
kubectl rollout status deployment/metadata-service -n itsm-platform

# 5. Rollback if needed
kubectl rollout undo deployment/metadata-service -n itsm-platform
```

---

## 13. API Reference for Admins

### 13.1 Tenant Management

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/tenants` | Register new tenant |
| GET | `/api/tenants` | List all tenants |
| GET | `/api/tenants/{id}` | Get tenant details |
| PUT | `/api/tenants/{id}` | Update tenant config |
| POST | `/api/tenants/{id}/suspend` | Suspend tenant |
| POST | `/api/tenants/{id}/activate` | Activate tenant |
| POST | `/api/tenants/{id}/deprovision` | Deprovision tenant |
| GET | `/api/admin/tenants/{id}/usage` | Tenant resource usage |

### 13.2 Schema Management

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/admin/tenants/{id}/schema/provision` | Provision base schema |
| POST | `/api/admin/tenants/{id}/schema/clone` | Clone from another tenant |
| GET | `/api/admin/tenants/{id}/schema/export` | Export tenant schema |
| POST | `/api/admin/tenants/{id}/schema/import` | Import tenant schema |
| GET | `/api/admin/tenants/{id}/schema/diff` | Compare schemas |

### 13.3 User Management

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/admin/tenants/{id}/users` | List tenant users |
| GET | `/api/admin/tenants/{id}/users/{uid}` | Get user details |
| POST | `/api/users` | Create user |
| PUT | `/api/tenant-admin/users/{id}/roles` | Assign roles |

### 13.4 Cross-Tenant Access

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/admin/tenants/{id}/table/{table}` | Query records as tenant |
| GET | `/api/admin/workflows/tenants/{id}/instances` | View workflows as tenant |
| GET | `/api/admin/audit/tenants/{id}/export` | Export audit trail |
| DELETE | `/api/admin/audit/tenants/{id}` | Purge audit data |
| GET | `/api/admin/files/tenants/{id}/usage` | File storage usage |
| GET | `/api/admin/schedules/tenants/{id}` | View scheduled jobs |

### 13.5 System Operations

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/actuator/health` | Health check |
| GET | `/actuator/metrics` | All metrics |
| POST | `/actuator/loggers/{name}` | Change log level |
| GET | `/actuator/threaddump` | Thread dump |
| GET | `/actuator/heapdump` | Heap dump |
| POST | `/api/admin/files/cleanup` | Trigger file cleanup |
| GET | `/api/admin/files/stats` | Platform file statistics |

---

## 14. CLI Tools

### 14.1 Tenant Provisioning Script

```bash
#!/bin/bash
# provision-tenant.sh — Creates and fully provisions a new tenant

TENANT_ID=$1
DISPLAY_NAME=$2
ADMIN_EMAIL=$3
PLATFORM_TOKEN=$4

if [ -z "$TENANT_ID" ] || [ -z "$DISPLAY_NAME" ]; then
  echo "Usage: ./provision-tenant.sh <tenantId> <displayName> [email] [token]"
  exit 1
fi

BASE_URL="http://localhost:8080"

echo "=== Provisioning tenant: $TENANT_ID ==="

# 1. Register
echo "Step 1: Registering tenant..."
curl -s -X POST "$BASE_URL/api/tenants" \
  -H "Authorization: Bearer $PLATFORM_TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"tenantId\":\"$TENANT_ID\",\"displayName\":\"$DISPLAY_NAME\",\"contactEmail\":\"$ADMIN_EMAIL\"}"

# 2. Provision schema
echo "Step 2: Provisioning base schema..."
curl -s -X POST "$BASE_URL:8081/api/admin/tenants/$TENANT_ID/schema/provision" \
  -H "Authorization: Bearer $PLATFORM_TOKEN"

# 3. Create tenant admin user
echo "Step 3: Creating admin user..."
curl -s -X POST "$BASE_URL:8090/api/users" \
  -H "Authorization: Bearer $PLATFORM_TOKEN" \
  -H "X-Tenant-Id: $TENANT_ID" \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"email\":\"$ADMIN_EMAIL\",\"password\":\"ChangeMe123!\",\"locale\":\"en\"}"

# 4. Verify
echo "Step 4: Verifying..."
RESPONSE=$(curl -s "$BASE_URL/api/tenants/$TENANT_ID" \
  -H "Authorization: Bearer $PLATFORM_TOKEN")
echo "Tenant status: $(echo $RESPONSE | grep -o '"status":"[^"]*"')"

echo "=== Tenant $TENANT_ID provisioned ==="
```

### 14.2 Health Check Script

```bash
#!/bin/bash
# health-check.sh — Verify all services are healthy

PORTS=(8080 8081 8082 8083 8084 8085 8086 8087 8088 8089
       8090 8091 8092 8093 8094 8095 8096 8097 8098 8099
       8100 8101 8102 8103 8104)

SERVICES=(gateway metadata record workflow rule-engine approval
          audit notification integration search security cmdb
          scheduler ai service-catalog knowledge risk release
          improvement file-repository continuity availability
          financial supplier portfolio governance)

UP=0
DOWN=0

for i in "${!PORTS[@]}"; do
  port=${PORTS[$i]}
  svc=${SERVICES[$i]}
  if curl -s -o /dev/null -w "%{http_code}" "http://localhost:$port/actuator/health" | grep -q 200; then
    echo "✓ $svc-service :$port"
    ((UP++))
  else
    echo "✗ $svc-service :$port — DOWN"
    ((DOWN++))
  fi
done

echo "=== $UP services UP, $DOWN services DOWN ==="
```

### 14.3 Bulk Tenant Schema Export

```bash
#!/bin/bash
# export-all-tenants.sh — Export schemas for all active tenants

TOKEN=$1

TENANTS=$(curl -s http://localhost:8080/api/tenants \
  -H "Authorization: Bearer $TOKEN" | grep -o '"tenantId":"[^"]*"' | cut -d'"' -f4)

mkdir -p tenant-schemas
for t in $TENANTS; do
  echo "Exporting $t..."
  curl -s "http://localhost:8081/api/admin/tenants/$t/schema/export" \
    -H "Authorization: Bearer $TOKEN" \
    > "tenant-schemas/$t-schema.json"
done
echo "All tenant schemas exported to tenant-schemas/"
```

---

## Appendix A: Configuration Reference

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `TENANT_RESOLUTION_MODE` | `subdomain` | Tenant resolution strategy |
| `TENANT_HEADER_NAME` | `X-Tenant-Id` | HTTP header for tenant ID |
| `DEFAULT_TENANT_ID` | `default` | Fallback tenant |
| `TENANT_PROVISIONING_ENABLED` | `true` | Allow tenant provisioning |
| `PLATFORM_ADMIN_ROLE` | `PLATFORM_ADMIN` | Role for cross-tenant access |
| `TENANT_ADMIN_ROLE` | `TENANT_ADMIN` | Role for tenant administration |
| `DB_HOST` | `postgres` | PostgreSQL hostname |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_USERNAME` | `itsm` | Database user |
| `DB_PASSWORD` | `itsm` | Database password |
| `KAFKA_BOOTSTRAP_SERVERS` | `kafka:9092` | Kafka broker |
| `REDIS_HOST` | `redis` | Redis hostname |
| `REDIS_PORT` | `6379` | Redis port |
| `TEMPORAL_HOST` | `temporal` | Temporal server |
| `TEMPORAL_PORT` | `7233` | Temporal gRPC port |
| `ELASTICSEARCH_HOST` | `elasticsearch` | ES hostname |
| `ELASTICSEARCH_PORT` | `9200` | ES port |
| `MINIO_ENDPOINT` | `http://minio:9000` | MinIO S3 endpoint |
| `MINIO_BUCKET` | `itsm-files` | Default file bucket |
| `JWT_SECRET` | (must be set) | HMAC signing key (min 256 bits) |
| `JWT_ACCESS_TOKEN_EXPIRY` | `86400000` | Access token TTL (ms) |
| `JWT_REFRESH_TOKEN_EXPIRY` | `604800000` | Refresh token TTL (ms) |

---

## Appendix B: Emergency Procedures

### Service Restart

```bash
# Docker
docker-compose restart metadata-service

# Kubernetes
kubectl rollout restart deployment/metadata-service -n itsm-platform
```

### Emergency Rollback

```bash
# K8s: rollback to previous deployment
kubectl rollout undo deployment/{service} -n itsm-platform

# Docker: revert to previous image tag
docker-compose down
# edit docker-compose.yml → change image tag
docker-compose up -d
```

### Force Clear All Tenant Contexts

```bash
# If a thread leaks a tenant context, restart the affected service
# No API endpoint for clearing specific tenant contexts
# (prevents accidental cross-tenant data exposure)
```

### Emergency Tenant Suspension

```bash
# Immediately block all access for a tenant
curl -X POST http://localhost:8080/api/tenants/{tenantId}/suspend \
  -H "Authorization: Bearer {platformAdminToken}"

# This stops ALL requests for that tenant at the TenantResolutionFilter level
# Existing requests complete, new requests are rejected
```
