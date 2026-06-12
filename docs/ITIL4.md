# ITIL 4 — Practical Specification Guide for the ITSM Platform

## Table of Contents

1. [What is ITIL 4? (In Plain English)](#1-what-is-itil-4)
2. [The Service Value System (SVS)](#2-the-service-value-system)
3. [The Service Value Chain](#3-the-service-value-chain)
4. [The 7 Guiding Principles](#4-the-7-guiding-principles)
5. [The Four Dimensions](#5-the-four-dimensions)
6. [ITIL 4 Practices — Complete Catalog](#6-itil-4-practices)
7. [Example Flows (The Specification in Action)](#7-example-flows)
8. [Platform Coverage Map](#8-platform-coverage-map)

---

## 1. What is ITIL 4?

**ITIL 4** is a framework for IT service management. Think of it as a **playbook** for running an IT organization that delivers value to the business — not just "keeping the lights on," but actively enabling business outcomes.

### The Core Idea

```
                        ITIL 4 IN ONE SENTENCE
┌──────────────────────────────────────────────────────────────────┐
│                                                                  │
│   Take demand/opportunity → Transform it through a chain of      │
│   activities → Deliver a valuable service outcome → Keep         │
│   improving it — guided by principles, supported by practices.   │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

### How ITIL 4 Differs from ITIL v3

| ITIL v3 | ITIL 4 |
|---------|--------|
| 26 processes | 34 **practices** (broader: processes + people + technology + partners) |
| Service Lifecycle (5 stages) | **Service Value Chain** (flexible, not linear) |
| Prescriptive ("do this") | **Flexible** ("use what works for you") |
| IT-centric | **Value-centric** (co-create with business) |
| On-premise world | **Cloud/DevOps/Agile-aware** |

---

## 2. The Service Value System

The **SVS** is the big picture — everything that turns opportunity/demand into value.

```
┌──────────────────────────────────────────────────────────────────────────┐
│                     THE SERVICE VALUE SYSTEM (SVS)                        │
│                                                                           │
│   ┌─────────────────────────────────────────────────────────────────┐    │
│   │                    GUIDING PRINCIPLES                             │    │
│   │   Focus on Value · Start Where You Are · Progress Iteratively    │    │
│   │   Collaborate · Think Holistically · Keep It Simple · Optimize   │    │
│   └─────────────────────────────────────────────────────────────────┘    │
│                                    ↓ influences everything               │
│   ┌─────────────────────────────────────────────────────────────────┐    │
│   │                      GOVERNANCE                                  │    │
│   │   Directing · Monitoring · Evaluating                            │    │
│   └─────────────────────────────────────────────────────────────────┘    │
│                                    ↓ directs                              │
│   ┌─────────────────────────────────────────────────────────────────┐    │
│   │                   SERVICE VALUE CHAIN                            │    │
│   │   Plan → Improve → Engage → Design & Transition → Obtain/Build  │    │
│   │                         → Deliver & Support                      │    │
│   └─────────────────────────────────────────────────────────────────┘    │
│                          ↓ supported by                                   │
│   ┌───────────────────────────────────────────────────────────────────┐  │
│   │                       34 PRACTICES                                 │  │
│   │   General Mgmt (14) · Service Mgmt (17) · Technical Mgmt (3)      │  │
│   └───────────────────────────────────────────────────────────────────┘  │
│                                    ↓ enabled by                           │
│   ┌─────────────────────────────────────────────────────────────────┐    │
│   │                     CONTINUAL IMPROVEMENT                        │    │
│   │   "How do we get better?" → applied at every level               │    │
│   └─────────────────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────────────────┘
```

### Key Insight

The SVS is **not a process**. It's a mental model. You don't "execute the SVS" — you use it to think about how your organization converts demand into value. Every practice, every principle, every dimension feeds into the value chain.

---

## 3. The Service Value Chain

The **SVC** is the engine — six activity areas that can be combined in any sequence (it's not linear).

```
┌─────────────────────────────────────────────────────────────────────┐
│                      SERVICE VALUE CHAIN                             │
│                                                                      │
│   DEMAND ──────────────────────────────────────────────► VALUE      │
│     │                                                      ▲        │
│     │    ┌──────────┐    ┌──────────┐    ┌──────────┐     │        │
│     ├───►│   PLAN   │───►│  IMPROVE │───►│  ENGAGE  │─────┤        │
│     │    └──────────┘    └──────────┘    └──────────┘     │        │
│     │          │               │               │           │        │
│     │          ▼               ▼               ▼           │        │
│     │    ┌──────────────────────────────────────────┐     │        │
│     └───►│         DESIGN & TRANSITION              │─────┤        │
│          │         OBTAIN / BUILD                   │     │        │
│          │         DELIVER & SUPPORT                │     │        │
│          └──────────────────────────────────────────┘     │        │
│                                                             │        │
│   OPPORTUNITY ─────────────────────────────────────────────┘        │
└─────────────────────────────────────────────────────────────────────┘
```

### The 6 Chain Activities — By Example

Let's trace a real scenario: **"Employees can't reset passwords themselves; HR spends 20 hours/week on it."**

| Activity | What Happens | Real Example |
|----------|-------------|--------------|
| **Plan** | Understand current state, define vision, build roadmap | Map current process: HR receives email → manually resets → confirms. Vision: self-service portal, 5-min reset. |
| **Improve** | Identify what must change, prioritize improvements | Gap analysis: need identity verification, password policy, audit trail. Prioritize: Phase 1 = self-service reset, Phase 2 = proactive expiry alerts. |
| **Engage** | Interact with stakeholders, understand needs | Survey 200 employees: "What frustrates you about password reset?" Discover: 40% need reset during non-business hours. |
| **Design & Transition** | Design the new service, manage deployment | Design: self-service portal with MFA challenge. Build: integrate with Active Directory. Test with 10 users. Roll out department by department. |
| **Obtain / Build** | Acquire or build components | Build the service-catalog entry, MFA microservice, notification template, knowledge article "How to reset your password." |
| **Deliver & Support** | Run the service, handle incidents | Go live. Monitor: reset success rate 98%, average time 3 minutes. HR workload drops from 20h to 2h/week. |

### The Chain is NOT Linear

You can go **Plan → Obtain/Build → Deliver** (simple new service) or **Deliver → Engage → Improve → Plan** (feedback loop from an incident) or **Plan → Engage → Design → Obtain → Deliver** (major new capability). The chain flexes to your scenario.

---

## 4. The 7 Guiding Principles

These are the **"lenses"** you apply to every decision. They replace rigid rules with practical wisdom.

| # | Principle | Plain English | Example (Password Reset) |
|---|-----------|---------------|--------------------------|
| 1 | **Focus on Value** | Everything you do must benefit the customer | "Reducing HR burden by 18h/week = $45,000/year saved." — quantify before building. |
| 2 | **Start Where You Are** | Don't reinvent; assess what already exists | "We already have AD, MFA infra, and a web portal. Reuse them." |
| 3 | **Progress Iteratively** | Small steps with feedback; no big bang | Phase 1: basic reset. Phase 2: MFA. Phase 3: proactive alerts. Each validated. |
| 4 | **Collaborate and Promote Visibility** | Involve everyone who touches the process | HR + Security + End Users + Help Desk all in design workshops. Shared dashboard for reset metrics. |
| 5 | **Think and Work Holistically** | Consider end-to-end impact on the whole system | Password reset affects: security posture, help desk load, user satisfaction, compliance audit. Address all. |
| 6 | **Keep It Simple and Practical** | Minimum process to achieve outcome | Three-click reset, not a 10-field form. Don't add manager approval — MFA is enough. |
| 7 | **Optimize and Automate** | Automate only after simplifying | First standardize the reset flow, then automate AD updates, then add AI-based anomaly detection for suspicious resets. |

---

## 5. The Four Dimensions

Every service must be considered from four angles. Missing any dimension = fragile service.

```
┌──────────────────────────────────────────────────────────────────────┐
│                        FOUR DIMENSIONS                               │
│                                                                      │
│   ┌─────────────────────────┐    ┌─────────────────────────┐        │
│   │  1. ORGANIZATIONS &     │    │  2. INFORMATION &        │        │
│   │     PEOPLE              │    │     TECHNOLOGY           │        │
│   │                         │    │                          │        │
│   │  Who does what? Skills? │    │  What data? What tools?  │        │
│   │  Culture? Roles?        │    │  Integration? Security?  │        │
│   └─────────────────────────┘    └─────────────────────────┘        │
│                                                                      │
│   ┌─────────────────────────┐    ┌─────────────────────────┐        │
│   │  3. PARTNERS &          │    │  4. VALUE STREAMS &      │        │
│   │     SUPPLIERS           │    │     PROCESSES            │        │
│   │                         │    │                          │        │
│   │  Who provides what?     │    │  How does work flow?     │        │
│   │  Contracts? SLAs?       │    │  Steps? Handoffs?        │        │
│   └─────────────────────────┘    └─────────────────────────┘        │
│                                                                      │
│   All four surround your service. Example: Password Reset            │
│                                                                      │
│   1. HELP DESK AGENTS handle escalations (People)                   │
│   2. AD + MFA + PORTAL + AUDIT LOG (Technology)                     │
│   3. OKTA IDENTITY PROVIDER (Supplier)                               │
│   4. Self-service flow: Verify id → Reset → Confirm → Log (Process) │
└──────────────────────────────────────────────────────────────────────┘
```

---

## 6. ITIL 4 Practices — Complete Catalog

ITIL 4 defines **34 practices** grouped into three categories. Each practice answers a specific question. Here's the complete catalog with what each one means in concrete terms.

### 6.1 General Management Practices (14)

These are business-level capabilities — every organization needs them.

| # | Practice | What It Answers | Platform Module |
|---|----------|----------------|-----------------|
| 1 | **Architecture Management** | How do all our systems, data, and processes fit together? | M26 Governance |
| 2 | **Continual Improvement** | How do we keep getting better — systematically, not randomly? | M20 Improvement |
| 3 | **Information Security Management** | How do we protect information while keeping it usable? | M4 Security |
| 4 | **Knowledge Management** | How do we capture, share, and reuse what we know? | M17 Knowledge |
| 5 | **Measurement & Reporting** | How do we know if things are working? What should we measure? | Observability stack |
| 6 | **Organizational Change Management** | How do we help people adapt to new ways of working? | M20 Improvement |
| 7 | **Portfolio Management** | Which services/investments should we fund, keep, or retire? | M25 Portfolio |
| 8 | **Project Management** | How do we deliver one-off initiatives on time and budget? | (Future) |
| 9 | **Relationship Management** | How do we build trust and alignment with stakeholders? | (Future) |
| 10 | **Risk Management** | What could go wrong, and what are we doing about it? | M18 Risk |
| 11 | **Service Financial Management** | What do services cost? Who pays? Are we efficient? | M23 Financial |
| 12 | **Strategy Management** | What's our direction, and how do services support it? | M26 Governance |
| 13 | **Supplier Management** | How do we manage vendors, contracts, and performance? | M24 Supplier |
| 14 | **Workforce & Talent Management** | Do we have the right people with the right skills? | M4 Security (users/roles) |

### 6.2 Service Management Practices (17)

These are day-to-day IT service operations.

| # | Practice | What It Answers | Platform Module |
|---|----------|----------------|-----------------|
| 15 | **Availability Management** | Can users access services when they need to? | M22 Availability |
| 16 | **Business Analysis** | Do we truly understand what the business needs? | (Future) |
| 17 | **Capacity & Performance Management** | Can the service handle current and future load? | M22 Availability |
| 18 | **Change Enablement** (formerly Change Management) | How do we safely make changes without breaking things? | Tables: ChangeRequest + M6 Workflow |
| 19 | **Incident Management** | When something breaks, how do we restore service fast? | Table: Incident + M6 Workflow |
| 20 | **IT Asset Management** | What hardware/software do we own? Where is it? What's its lifecycle? | M12 CMDB |
| 21 | **Monitoring & Event Management** | What's happening in our environment right now? | Observability stack |
| 22 | **Problem Management** | Why did this incident happen, and how do we prevent recurrence? | Table: Problem |
| 23 | **Release Management** | How do we safely deploy new versions to production? | M19 Release |
| 24 | **Service Catalog Management** | What services do we offer, and how do users request them? | M16 Service Catalog |
| 25 | **Service Configuration Management** | What CIs exist, how do they relate, and what depends on what? | M12 CMDB |
| 26 | **Service Continuity Management** | If disaster strikes, how do we keep critical services running? | M21 Continuity |
| 27 | **Service Design** | How do we design services that meet needs now and in the future? | (Future) |
| 28 | **Service Desk** | How do users get help when they need it? | Table: Incident + M3 Record |
| 29 | **Service Level Management** | Are we meeting our promises? What SLAs do we commit to? | SLA engine |
| 30 | **Service Request Management** | How do users request standard, pre-approved things? | M16 Service Catalog |
| 31 | **Service Validation & Testing** | How do we know a new service works before going live? | M19 Release (testing phase) |
| 32 | **Deployment Management** | How do we move changes from build to production? | M19 Release + M11 Integration |

### 6.3 Technical Management Practices (3)

These are deeply technical capabilities.

| # | Practice | What It Answers | Platform Module |
|---|----------|----------------|-----------------|
| 33 | **Deployment Management** (same as 32) | Technical movement of changes into production | M19 Release |
| 34 | **Infrastructure & Platform Management** | How do we manage underlying infra (servers, networks, cloud)? | M12 CMDB + M11 Integration |
| 35 | **Software Development & Management** | How do we build, test, and maintain custom software? | M15 DSL Parser + platform extensibility |

---

## 7. Example Flows (The Specification in Action)

This is the most important section. These flows show **how ITIL 4 practices work together** in real scenarios. Each flow maps the complete journey through the Service Value Chain.

### 7.1 Incident Management Flow

**Scenario:** A customer reports that the payment gateway returns "504 Gateway Timeout."

```
┌──────────────────────────────────────────────────────────────────────────┐
│               INCIDENT MANAGEMENT — ITIL 4 FLOW                          │
│                                                                           │
│  ENGAGE                          DELIVER & SUPPORT                       │
│  ──────                          ──────────────────                       │
│                                                                           │
│  User calls /                    ┌──────────────────────┐                │
│  submits ticket ────────────────►│ 1. INCIDENT LOGGING  │                │
│  "Cannot pay,                    │ Record in Incident   │                │
│   getting 504"                   │ table via platform   │                │
│                                  └──────────┬───────────┘                │
│                                             │                             │
│                                  ┌──────────▼───────────┐                │
│                                  │ 2. CLASSIFICATION    │                │
│                                  │ Category: Payment     │                │
│                                  │ Impact: High (revenue)│                │
│                                  │ Urgency: Critical     │                │
│                                  │ Priority = P1         │                │
│                                  └──────────┬───────────┘                │
│                                             │                             │
│                                  ┌──────────▼───────────┐                │
│                                  │ 3. DIAGNOSIS         │                │
│                                  │ Check: gateway logs,  │                │
│                                  │ DB connections,       │                │
│                                  │ upstream provider     │                │
│                                  │ → Root: DB pool       │                │
│                                  │   exhausted           │                │
│                                  └──────────┬───────────┘                │
│                                             │                             │
│                                  ┌──────────▼───────────┐                │
│  Workaround:                     │ 4. RESOLUTION        │                │
│  "Increase DB pool,              │ Action: Increase pool │                │
│   restart gateway"               │ size from 20→100     │                │
│◄─────────────────────────────────┤ Verify: 200 OK       │                │
│                                  └──────────┬───────────┘                │
│                                             │                             │
│                                  ┌──────────▼───────────┐                │
│  User confirms:                  │ 5. CLOSURE           │                │
│  "Payment successful" ──────────►│ Status → Resolved     │                │
│                                  │ Close incident        │                │
│                                  └──────────────────────┘                │
│                                                                           │
│  PRACTICES INVOLVED:                                                      │
│  ✓ Incident Management (primary)                                          │
│  ✓ Service Desk (first point of contact)                                  │
│  ✓ Monitoring & Event Management (alert triggered)                        │
│  ✓ Knowledge Management (search KB for similar 504 incidents)             │
│  ✓ Service Level Management (SLA: P1 resolve within 1 hour)              │
│                                                                           │
│  ─────────────────────────────────────────────────────────────────────    │
│  POST-INCIDENT (Problem Management kicks in)                              │
│                                                                           │
│  IMPROVE                                                                  │
│  ───────                                                                  │
│  ┌──────────────────────┐    ┌──────────────────────┐                     │
│  │ PROBLEM CREATED      │───►│ ROOT CAUSE ANALYSIS  │                     │
│  │ "DB pool exhaustion  │    │ Why did pool exhaust? │                    │
│  │  under peak load"    │    │ → Connection leak     │                    │
│  └──────────────────────┘    │   in payment adapter  │                    │
│                              └──────────┬───────────┘                    │
│                                         │                                 │
│                              ┌──────────▼───────────┐                    │
│                              │ PERMANENT FIX        │                    │
│                              │ Fix connection leak   │                    │
│                              │ Add pool monitoring   │                    │
│                              │ Link to Change CR-042 │                    │
│                              └──────────────────────┘                    │
│                                                                           │
│  PRACTICES INVOLVED:                                                      │
│  ✓ Problem Management (root cause, permanent fix)                         │
│  ✓ Change Enablement (Change Request to deploy fix)                       │
│  ✓ Continual Improvement (prevent recurrence)                             │
└──────────────────────────────────────────────────────────────────────────┘
```

### 7.2 Change Enablement Flow

**Scenario:** Deploy the connection leak fix from the problem investigation above.

```
┌──────────────────────────────────────────────────────────────────────────┐
│              CHANGE ENABLEMENT — ITIL 4 FLOW                              │
│                                                                           │
│  PLAN                             DESIGN & TRANSITION                     │
│  ────                             ──────────────────                      │
│                                                                           │
│  ┌──────────────────────┐                                                  │
│  │ 1. CHANGE REQUEST    │                                                  │
│  │ Type: Normal          │                                                 │
│  │ Priority: High        │                                                 │
│  │ Risk level: Low       │                                                │
│  │ (simple code fix)     │                                                │
│  └──────────┬───────────┘                                                │
│             │                                                             │
│  ┌──────────▼───────────┐                                                │
│  │ 2. ASSESS & AUTHORIZE│                                                │
│  │ Technical: Reviewed   │                                                │
│  │ Business: CAB fast-   │                                                │
│  │ track (low risk)      │                                                │
│  │ → APPROVED           │                                                │
│  └──────────┬───────────┘                                                │
│             │                                                             │
│  OBTAIN / BUILD                                                          │
│  ──────────────                                                          │
│             │                                                             │
│  ┌──────────▼───────────┐    ┌──────────────────────┐                    │
│  │ 3. DEVELOP & TEST    │───►│ 4. VALIDATE          │                    │
│  │ Fix connection leak  │    │ Unit tests pass      │                    │
│  │ in payment adapter   │    │ Load test: 1000 TPS  │                    │
│  │ Add pool monitoring  │    │ Peer review approved │                    │
│  │ Add alert at 80%     │    │ UAT sign-off ✓       │                    │
│  └──────────────────────┘    └──────────┬───────────┘                    │
│                                         │                                 │
│  DELIVER & SUPPORT                      │                                 │
│  ─────────────────                      │                                 │
│                                         │                                 │
│  ┌──────────────────────┐    ┌──────────▼───────────┐                    │
│  │ 6. POST-DEPLOY       │◄───┤ 5. DEPLOY            │                    │
│  │ VERIFICATION         │    │ Deploy to production │                    │
│  │ Monitor for 2 hours  │    │ following release    │                    │
│  │ Pool usage: 35%      │    │ playbook steps       │                    │
│  │ Zero connection      │    │ Canary → 10% → 100%  │                    │
│  │ errors               │    │                      │                    │
│  └──────────┬───────────┘    └──────────────────────┘                    │
│             │                                                             │
│  ┌──────────▼───────────┐                                                │
│  │ 7. CLOSE & REVIEW    │                                                │
│  │ Status → Deployed     │                                                │
│  │ Link to Problem PRB-1 │                                               │
│  │ "Fix verified: pool   │                                                │
│  │  stable under load"   │                                                │
│  └──────────────────────┘                                                │
│                                                                           │
│  PRACTICES INVOLVED:                                                      │
│  ✓ Change Enablement (the change record, CAB, authorization)              │
│  ✓ Release Management (release package, deployment plan)                  │
│  ✓ Deployment Management (actual technical deployment)                    │
│  ✓ Service Validation & Testing (UAT, load test, peer review)             │
│  ✓ Risk Management (risk assessment: low risk = fast-track CAB)          │
│  ✓ Knowledge Management (update KB with resolution)                       │
│  ✓ Service Configuration Management (update CI: payment-gateway v2.1.1)   │
└──────────────────────────────────────────────────────────────────────────┘
```

### 7.3 Service Request Flow (Self-Service Catalog)

**Scenario:** New employee needs a laptop, email account, and VPN access.

```
┌──────────────────────────────────────────────────────────────────────────┐
│             SERVICE REQUEST MANAGEMENT — ITIL 4 FLOW                      │
│                                                                           │
│  ENGAGE                                                                  │
│  ──────                                                                  │
│  ┌──────────────────────┐                                                │
│  │ 1. BROWSE CATALOG    │                                                │
│  │ User logs in to       │                                                │
│  │ self-service portal   │                                                │
│  │ → "New Employee       │                                                │
│  │    Onboarding"        │                                                │
│  └──────────┬───────────┘                                                │
│             │                                                             │
│  ┌──────────▼───────────┐                                                │
│  │ 2. FILL REQUEST FORM │                                                │
│  │ Employee Name: Jane   │                                                │
│  │ Department: Engineering                                                │
│  │ Start Date: July 1    │                                                │
│  │ Laptop: MacBook Pro   │                                                │
│  │ Software: VS Code,    │                                                │
│  │ Docker, Slack         │                                                │
│  └──────────┬───────────┘                                                │
│             │                                                             │
│  DESIGN & TRANSITION / OBTAIN & BUILD                                    │
│  ───────────────────────────────────                                     │
│             │                                                             │
│  ┌──────────▼───────────┐                                                │
│  │ 3. APPROVAL          │                                                │
│  │ → Manager auto-       │                                                │
│  │   notified            │                                                │
│  │ → Approves with note: │                                                │
│  │   "Add GitHub access" │                                                │
│  └──────────┬───────────┘                                                │
│             │                                                             │
│  ┌──────────▼───────────┐                                                │
│  │ 4. FULFILLMENT       │◄─── Orchestrated by workflow engine            │
│  │                       │                                                │
│  │  ┌─────────────────┐  │                                                │
│  │  │ IT: Create email │  │  → Calls Azure AD via Integration Service     │
│  │  │     account      │  │                                                │
│  │  ├─────────────────┤  │                                                │
│  │  │ IT: Provision    │  │  → Calls MDM via Integration Service          │
│  │  │     laptop       │  │                                                │
│  │  ├─────────────────┤  │                                                │
│  │  │ IT: Grant VPN    │  │  → Calls VPN gateway via Integration          │
│  │  │     access       │  │                                                │
│  │  ├─────────────────┤  │                                                │
│  │  │ Facilities:      │  │  → Creates task for facilities team           │
│  │  │     desk setup   │  │                                                │
│  │  └─────────────────┘  │                                                │
│  └──────────┬───────────┘                                                │
│             │                                                             │
│  ┌──────────▼───────────┐                                                │
│  │ 5. NOTIFICATION      │                                                │
│  │ Email to manager:     │                                                │
│  │ "Jane's accounts      │                                                │
│  │  ready. Laptop at     │                                                │
│  │  IT desk."            │                                                │
│  │ + Welcome email to    │                                                │
│  │  Jane (scheduled for  │                                                │
│  │  Day 1)               │                                                │
│  └──────────────────────┘                                                │
│                                                                           │
│  PRACTICES INVOLVED:                                                      │
│  ✓ Service Request Management (the request lifecycle)                     │
│  ✓ Service Catalog Management (the catalog entry, form, pricing)          │
│  ✓ Service Level Management (SLA: onboard within 3 business days)        │
│  ✓ Knowledge Management (KB: "What to expect on your first day")          │
│  ✓ IT Asset Management (laptop assigned to Jane in CMDB)                  │
│  ✓ Service Configuration Management (CIs: email account, VPN access)      │
│  ✓ Monitoring & Event Management (track fulfillment time)                │
└──────────────────────────────────────────────────────────────────────────┘
```

### 7.4 Problem Management Flow (Root Cause → Permanent Fix)

**Scenario:** A recurring database timeout that causes 15 incidents over 2 weeks.

```
┌──────────────────────────────────────────────────────────────────────────┐
│               PROBLEM MANAGEMENT — ITIL 4 FLOW                            │
│                                                                           │
│  DELIVER & SUPPORT                                                       │
│  ─────────────────                                                       │
│  ┌──────────────────────┐                                                │
│  │ 1. PROBLEM DETECTION │                                                │
│  │ Trigger: 3+ P1        │                                                │
│  │ incidents in 7 days   │                                                │
│  │ pattern detected by   │                                                │
│  │ AI similarity engine  │                                                │
│  └──────────┬───────────┘                                                │
│             │                                                             │
│  ┌──────────▼───────────┐    ┌──────────────────────┐                    │
│  │ 2. PROBLEM LOGGING   │───►│ 3. PRIORITIZATION    │                    │
│  │ "Recurring DB timeout │   │ Impact: High          │                    │
│  │  on payment service"  │   │ Urgency: High         │                    │
│  │ Link incidents:        │   │ Priority: Critical    │                    │
│  │ INC-101,102,104,107...│   │ (revenue impact)      │                    │
│  └──────────────────────┘    └──────────┬───────────┘                    │
│                                         │                                 │
│  IMPROVE                                │                                 │
│  ───────                                │                                 │
│                                         │                                 │
│  ┌──────────────────────────────────────▼───────────────────────────────┐│
│  │ 4. ROOT CAUSE ANALYSIS (5 Whys)                                      ││
│  │                                                                       ││
│  │  Why did DB timeout?                                                  ││
│  │    → Connection pool exhausted (max 50 connections)                   ││
│  │  Why did pool exhaust?                                                ││
│  │    → Payment adapter wasn't returning connections to pool             ││
│  │  Why wasn't adapter returning connections?                            ││
│  │    → Connection leak in error handling path: on timeout,              ││
│  │      connection opened but not closed in catch block                  ││
│  │  Why wasn't this caught earlier?                                      ││
│  │    → No pool usage monitoring. No alert at 80% threshold.             ││
│  │  ROOT CAUSE: Missing finally block in error handler                   ││
│  │  CONTRIBUTING: No pool monitoring (would have caught early)           ││
│  └──────────────────────────────────────────────────────────────────────┘│
│                                                                           │
│  OBTAIN / BUILD                                                          │
│  ──────────────                                                          │
│  ┌──────────────────────┐    ┌──────────────────────┐                    │
│  │ 5. WORKAROUND        │───►│ 6. PERMANENT FIX     │                    │
│  │ Document if needed:   │    │ Fix code: add finally │                   │
│  │ "Restart payment-gw   │    │ block to close conn   │                    │
│  │  pod to reset pool"   │    │ Add pool metric       │                    │
│  │ (temporary only)      │    │ Alert at 70% usage    │                    │
│  └──────────────────────┘    └──────────┬───────────┘                    │
│                                         │                                 │
│  ┌──────────────────────┐    ┌──────────▼───────────┐                    │
│  │ 8. CLOSURE           │◄───┤ 7. VERIFICATION      │                    │
│  │ Verify: zero timeout  │   │ Deploy fix via CR-042 │                    │
│  │ incidents in 30 days  │   │ Monitor 2 weeks:      │                    │
│  │ KEDB entry: "DB pool  │   │ Pool max: 35%         │                    │
│  │  exhaustion root      │   │ Alert: none           │                    │
│  │  cause & solution"    │   │ Incidents: 0          │                    │
│  └──────────────────────┘    └──────────────────────┘                    │
│                                                                           │
│  PRACTICES INVOLVED:                                                      │
│  ✓ Problem Management (detect, log, analyze root cause, permanent fix)    │
│  ✓ Incident Management (linked incidents, workaround)                     │
│  ✓ Change Enablement (CR-042 to deploy the fix)                           │
│  ✓ Knowledge Management (KEDB entry: error → symptoms → fix)             │
│  ✓ Continual Improvement (add monitoring to prevent recurrence)           │
│  ✓ Measurement & Reporting (trend: DB timeout incidents → 0)             │
└──────────────────────────────────────────────────────────────────────────┘
```

### 7.5 Integrated Flow — Service Value Chain in Practice

This shows how the entire SVC works together across multiple practices for one business need.

```
┌──────────────────────────────────────────────────────────────────────────┐
│      END-TO-END SERVICE VALUE CHAIN — "New Customer Portal"              │
│                                                                           │
│   BUSINESS NEED: "Customers want self-service access to their orders,     │
│                   invoices, and support tickets."                         │
│                                                                           │
│  ┌────────────────────────────────────────────────────────────────────┐  │
│  │ PLAN                                                                │  │
│  │                                                                     │  │
│  │ • Strategy Management: "Aligns with our digital-first vision"       │  │
│  │ • Portfolio Management: Business case: $200K cost, $500K benefit    │  │
│  │ • Risk Management: Data exposure risk if auth is weak               │  │
│  │ • Service Financial Management: Budget approved, chargeback model   │  │
│  │                                                                     │  │
│  │ Output: APPROVED BUSINESS CASE + BUDGET + ROADMAP                   │  │
│  └────────────────────────────────┬───────────────────────────────────┘  │
│                                   │                                       │
│  ┌────────────────────────────────▼───────────────────────────────────┐  │
│  │ ENGAGE                                                              │  │
│  │                                                                     │  │
│  │ • Relationship Management: Monthly steering committee with business │  │
│  │ • Service Desk: Gather current pain points from support tickets     │  │
│  │ • Business Analysis: User interviews → 5 must-have features         │  │
│  │                                                                     │  │
│  │ Output: DETAILED REQUIREMENTS + STAKEHOLDER ALIGNMENT               │  │
│  └────────────────────────────────┬───────────────────────────────────┘  │
│                                   │                                       │
│  ┌────────────────────────────────▼───────────────────────────────────┐  │
│  │ DESIGN & TRANSITION                                                 │  │
│  │                                                                     │  │
│  │ • Architecture Management: Portal frontend → API gateway → services │  │
│  │ • Service Design: User journey maps, wireframes, API contracts      │  │
│  │ • Service Configuration Mgmt: New CIs registered in CMDB            │  │
│  │ • Service Validation & Testing: UAT with 20 pilot customers         │  │
│  │ • Change Enablement: CAB approval for go-live                       │  │
│  │                                                                     │  │
│  │ Output: DESIGN DOCUMENTS + TEST RESULTS + CAB APPROVAL              │  │
│  └────────────────────────────────┬───────────────────────────────────┘  │
│                                   │                                       │
│  ┌────────────────────────────────▼───────────────────────────────────┐  │
│  │ OBTAIN / BUILD                                                      │  │
│  │                                                                     │  │
│  │ • Software Development & Mgmt: Build portal (React), APIs (Spring)  │  │
│  │ • Supplier Management: Okta for customer identity (SLA: 99.95%)     │  │
│  │ • IT Asset Management: Procure SSL certs, register in CMDB          │  │
│  │ • Knowledge Management: Write KB articles for customer self-help    │  │
│  │ • Service Catalog Mgmt: Add "Customer Portal Access" to catalog     │  │
│  │                                                                     │  │
│  │ Output: BUILT & TESTED SERVICE + KB ARTICLES + CATALOG ENTRY        │  │
│  └────────────────────────────────┬───────────────────────────────────┘  │
│                                   │                                       │
│  ┌────────────────────────────────▼───────────────────────────────────┐  │
│  │ DELIVER & SUPPORT                                                   │  │
│  │                                                                     │  │
│  │ • Release Management: Go-live package (portal v1.0, API v2.1)       │  │
│  │ • Deployment Management: Canary deploy → 5% → 50% → 100%           │  │
│  │ • Service Desk: Portal support queue created with 4 agents          │  │
│  │ • Incident Management: P1/P2 flow defined for portal outage         │  │
│  │ • Service Level Management: Portal availability SLA: 99.9%          │  │
│  │ • Monitoring & Event Mgmt: Dashboard, alerts, synthetic checks      │  │
│  │ • Availability Management: Track MTTF/MTTR for portal               │  │
│  │ • Capacity & Performance: Auto-scale at 70% CPU                     │  │
│  │                                                                     │  │
│  │ Output: LIVE SERVICE + SLAs + MONITORING + SUPPORT PROCESS          │  │
│  └────────────────────────────────┬───────────────────────────────────┘  │
│                                   │                                       │
│  ┌────────────────────────────────▼───────────────────────────────────┐  │
│  │ IMPROVE (runs continuously, feeds back into PLAN)                   │  │
│  │                                                                     │  │
│  │ • Continual Improvement: Monthly CSI review: CSAT 4.2/5 → target 4.5│  │
│  │ • Measurement & Reporting: Dashboard sent to stakeholders weekly    │  │
│  │ • Problem Management: 3 recurring "login timeout" → root cause fix  │  │
│  │ • Knowledge Management: Update KB from resolved incidents monthly   │  │
│  │                                                                     │  │
│  │ Output: IMPROVEMENT BACKLOG → feeds into next PLAN cycle            │  │
│  └────────────────────────────────────────────────────────────────────┘  │
│                                                                           │
│  EVERY PRACTICE listed above participated in delivering ONE business     │
│  outcome. This is the SVS in action — not a linear process, but a         │
│  system where value flows through interconnected practices.               │
└──────────────────────────────────────────────────────────────────────────┘
```

### 7.6 SLA Lifecycle Flow

**Scenario:** An SLA definition "P1 incidents must be resolved within 1 hour" — how it's tracked, warned, breached, escalated.

```
┌──────────────────────────────────────────────────────────────────────────┐
│                    SLA LIFECYCLE — ITIL 4 FLOW                            │
│                                                                           │
│  PLAN (SLA Definition)                                                   │
│  ──────────────────────                                                  │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │ SLA: P1 Incident Resolution                                       │   │
│  │ Table: Incident                                                   │   │
│  │ Condition: priority == "P1" && status != "Resolved"               │   │
│  │ Target: 1 hour from created_at                                    │   │
│  │ Warning: 45 minutes (75% of target)                               │   │
│  │ Breach Action: Notify service owner + create escalation task      │   │
│  │ Applicable: Monday-Friday 08:00-18:00 (business hours)            │   │
│  └──────────────────────────────────────────────────────────────────┘   │
│                                                                           │
│  DELIVER & SUPPORT (SLA Tracking)                                        │
│  ────────────────────────────────                                        │
│                                                                           │
│  P1 Incident Created                                                      │
│  │ 08:00 AM                                                              │
│  │ sla_tracking record: status=ACTIVE, target=09:00, warn=08:45          │
│  ▼                                                                        │
│  ┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐        │
│  │ ACTIVE   │────►│ WARNING  │────►│ BREACHED │────►│ESCALATED │        │
│  │ 08:00    │     │ 08:45    │     │ 09:00    │     │ 09:15    │        │
│  │          │     │          │     │          │     │          │        │
│  │Timer     │     │Notify    │     │Notify    │     │Escalate  │        │
│  │started   │     │assignee  │     │svc owner │     │to mgr    │        │
│  └──────────┘     └──────────┘     └──────────┘     └──────────┘        │
│       │                                                     │            │
│       │               ┌──────────┐                          │            │
│       └──────────────►│FULFILLED │                          │            │
│        (if resolved   │08:30     │                          │            │
│         within time)  │within SLA│                          │            │
│                       └──────────┘                          │            │
│                                                             │            │
│  IMPROVE (SLA Review)                                                    │
│  ────────────────────                                                    │
│  ┌──────────────────────────────────────────────────────────────────┐   │
│  │ Monthly SLA Report:                                               │   │
│  │ • SLA met: 94% of P1s resolved within 1 hour                     │   │
│  │ • SLA breached: 6% — root causes: after-hours staffing gap       │   │
│  │ • Action: Extend P1 support to 24/7 with on-call rotation        │   │
│  │ • Escalation effectiveness: Avg escalation→resolution 12 min     │   │
│  └──────────────────────────────────────────────────────────────────┘   │
│                                                                           │
│  PRACTICES INVOLVED:                                                      │
│  ✓ Service Level Management (SLA definition, tracking, reporting)         │
│  ✓ Incident Management (the work being tracked)                           │
│  ✓ Monitoring & Event Management (timer events: warning_at, breach_at)    │
│  ✓ Continual Improvement (review → action: 24/7 coverage)                │
│  ✓ Measurement & Reporting (monthly SLA dashboard)                        │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## 8. Platform Coverage Map

How this platform maps to the 34 ITIL 4 practices.

```
PRACTICE                              COVERAGE    IMPLEMENTED VIA
─────────────────────────────────────────────────────────────────────
General Management (14)
─────────────────────────────────────────────────────────────────────
 1. Architecture Management           ✓ FULL     M26 Governance
 2. Continual Improvement             ✓ FULL     M20 Improvement Service
 3. Information Security              ✓ FULL     M4 Security Service
 4. Knowledge Management              ✓ FULL     M17 Knowledge Service
 5. Measurement & Reporting            ✓ FULL     Observability stack
 6. Org Change Management             ◐ PARTIAL  M20 Improvement (tooling)
 7. Portfolio Management              ✓ FULL     M25 Portfolio Service
 8. Project Management                ✗ FUTURE   —
 9. Relationship Management           ✗ FUTURE   —
10. Risk Management                   ✓ FULL     M18 Risk Service
11. Service Financial Management      ✓ FULL     M23 Financial Service
12. Strategy Management               ◐ PARTIAL  M26 Governance
13. Supplier Management               ✓ FULL     M24 Supplier Service
14. Workforce & Talent                ◐ PARTIAL  M4 Security (users/roles/groups)

Service Management (17)
─────────────────────────────────────────────────────────────────────
15. Availability Management           ✓ FULL     M22 Availability Service
16. Business Analysis                 ✗ FUTURE   —
17. Capacity & Performance            ✓ FULL     M22 Availability (capacity forecasting)
18. Change Enablement                 ✓ FULL     ChangeRequest table + M6 Workflow
19. Incident Management               ✓ FULL     Incident table (DSL) + M6 Workflow
20. IT Asset Management               ✓ FULL     M12 CMDB Service
21. Monitoring & Event Management     ✓ FULL     Observability + Prometheus/Grafana
22. Problem Management                ✓ FULL     Problem table (DSL) + M6 Workflow
23. Release Management                ✓ FULL     M19 Release Service
24. Service Catalog Management        ✓ FULL     M16 Service Catalog Service
25. Service Configuration Mgmt        ✓ FULL     M12 CMDB Service
26. Service Continuity Management     ✓ FULL     M21 Continuity Service
27. Service Design                    ✗ FUTURE   —
28. Service Desk                      ✓ FULL     Generic Record Controller (Incident table)
29. Service Level Management          ✓ FULL     SLA engine (in workflow service)
30. Service Request Management        ✓ FULL     M16 Service Catalog (fulfillment workflow)
31. Service Validation & Testing      ◐ PARTIAL  M19 Release (testing phase)
32. Deployment Management             ✓ FULL     M19 Release + M11 Integration Service

Technical Management (3)
─────────────────────────────────────────────────────────────────────
33. Deployment Management             ✓ FULL     (same as 32)
34. Infrastructure & Platform Mgmt    ✓ FULL     M12 CMDB + M11 Integration + M9 Scheduler
35. Software Development & Mgmt       ✓ FULL     M15 DSL Parser + plugin system + external functions

─────────────────────────────────────────────────────────────────────
TOTAL:  29 FULL  |  4 PARTIAL  |  5 FUTURE  |  COVERAGE: 33/38 (87%)
         (counting 32+33 as one)
Fully covered by modules M1-M26 + infrastructure + DSL.
```

---

## Quick Reference: "Which Practice When?"

A cheat-sheet for common situations:

| Situation | Primary Practice(s) | What To Do |
|-----------|-------------------|------------|
| Something is broken | Incident Management | Log → Classify → Diagnose → Resolve → Close |
| Something keeps breaking | Problem Management | Find root cause → Permanent fix → KEDB |
| Need to make a change | Change Enablement | Assess risk → Get authorization → Deploy → Verify |
| User wants something standard | Service Request Management | Browse catalog → Submit → Approve → Fulfill |
| Need to know what we have | Service Configuration Management | Register CI → Map relations → Keep updated |
| Service is slow/unavailable | Availability + Capacity Management | Measure → Diagnose → Scale/optimize |
| New service needed | All SVC activities | Plan → Engage → Design → Build → Deliver → Improve |
| Vendor isn't performing | Supplier Management | Review contract → Scorecard → Service improvement plan |
| What could go wrong? | Risk Management | Identify → Assess likelihood/impact → Treat → Monitor |
| Are we getting better? | Continual Improvement | Measure baseline → Set target → Implement → Review |

---

## Summary: ITIL 4 in One Page

```
┌──────────────────────────────────────────────────────────────────────────┐
│                         ITIL 4 — ONE PAGE SUMMARY                         │
│                                                                           │
│  CORE IDEA: Value is co-created through a system of interconnected        │
│             practices, guided by principles, enabled by technology.       │
│                                                                           │
│  THE SYSTEM:                                                              │
│  ┌──────────────────────────────────────────────────────────────┐        │
│  │ GUIDING PRINCIPLES ──► SERVICE VALUE CHAIN ──► PRACTICES    │        │
│  │ (7 lenses for        (6 activities,        (34 capabilities  │        │
│  │  every decision)     any sequence)          to execute with)  │        │
│  │                                                              │        │
│  │ All wrapped in GOVERNANCE and driven by CONTINUAL IMPROVEMENT│        │
│  └──────────────────────────────────────────────────────────────┘        │
│                                                                           │
│  THE 6 VALUE CHAIN ACTIVITIES:                                            │
│  Plan → Improve → Engage → Design & Transition → Obtain/Build             │
│                        → Deliver & Support                                │
│                                                                           │
│  THE 7 PRINCIPLES:                                                        │
│  1. Focus on Value     2. Start Where You Are   3. Progress Iteratively   │
│  4. Collaborate         5. Think Holistically    6. Keep It Simple        │
│  7. Optimize & Automate                                                   │
│                                                                           │
│  THIS PLATFORM COVERS: 29 of 34 practices fully, 4 partially             │
│  Across 26 microservices + DSL + observability + deployment infra        │
└──────────────────────────────────────────────────────────────────────────┘
```
