// =============================================================================
// ITSM Platform - Base Platform DSL
// Core service management types, tables, workflows, rules, SLAs, and security
// =============================================================================

// ---------------------------------------------------------------------------
// Value Types
// ---------------------------------------------------------------------------

type Address {
    string line1 required
    string line2
    string city required
    string state required
    string postalCode required
    string country default "US"
    geoLocation geo
}

type geoLocation {
    decimal latitude range (-90, 90)
    decimal longitude range (-180, 180)
    string plusCode
}

type ContactInfo {
    string email required
    string phone
    string mobile
    boolean preferMobile default false
}

type WorkNote {
    string noteText required
    reference author -> User
    datetime createdAt
    string visibility default "Internal" values ("Internal", "External")
}

type AttachmentInfo {
    string fileName required
    string mimeType
    string storageKey required
    decimal sizeBytes
    reference uploadedBy -> User
    datetime uploadedAt
}

// ---------------------------------------------------------------------------
// Foundation Tables
// ---------------------------------------------------------------------------

table User {
    string userId required unique
    string firstName required
    string lastName required
    string email required unique
    string userName required unique
    string passwordHash required
    ContactInfo contact
    Address address
    boolean active default true
    boolean vip default false
    string title
    string department
    reference manager -> User
    list<string> roles
    list<string> groups
    datetime lastLogin
    datetime createdAt
    datetime updatedAt
}

table Group {
    string name required unique
    string description
    string type values ("assignment", "approval", "read-only", "watch")
    string email
    reference manager -> User
    list<string> members
    boolean active default true
}

table ServiceOffering {
    string name required unique
    string description required
    string category
    string serviceType values ("Business", "Technical", "Infrastructure")
    string status default "Active" values ("Active", "Retired", "Draft")
    decimal baseCost
    string fulfillmentType values ("Manual", "Automated", "Hybrid")
    json catalogSchema
    reference owningGroup -> Group
    reference serviceOwner -> User
    list<string> fulfillmentSteps
    boolean availableOnPortal default true
    datetime effectiveFrom
    datetime effectiveTo
}

table ApprovalRequest {
    string number required unique
    string state default "Requested" values ("Requested", "Approved", "Rejected", "Cancelled")
    string approvalType values ("CAB", "Manager", "Security", "Financial")
    reference approver -> User
    reference approvalGroup -> Group
    string comments
    datetime requestedAt
    datetime decidedAt
    string decision
    reference requestedBy -> User
    reference relatedRecord table (*)
}

table CatalogItem {
    string name required unique
    string shortDescription
    string description
    string category
    string type values ("Service", "Hardware", "Software", "Access")
    decimal price
    string currency default "USD"
    boolean available default true
    reference fulfillmentGroup -> Group
    json variables
    string icon
    integer displayOrder default 0
}

// ---------------------------------------------------------------------------
// Core ITSM Tables
// ---------------------------------------------------------------------------

table Task {
    string number required unique
    string shortDescription
    string description
    string state default "New"
    string priority default "P4" values ("P1", "P2", "P3", "P4")
    string impact default "Medium" values ("High", "Medium", "Low")
    string urgency default "Medium" values ("High", "Medium", "Low")
    reference assignmentGroup -> Group
    reference assignedTo -> User
    string resolution
    datetime dueDate
    datetime resolvedAt
    datetime closedAt
    list<WorkNote> workNotes
    list<AttachmentInfo> attachments
    reference createdBy -> User
    reference updatedBy -> User
    datetime createdAt
    datetime updatedAt
}

table Incident extends Task {
    string category
    string subcategory
    string severity values ("S1", "S2", "S3", "S4")
    boolean majorIncident default false
    reference parentIncident -> Incident
    string jiraKey
    string jiraUrl
    string pdIncidentId
    reference caller -> User
    string affectedService
    string affectedConfigurationItem
    string closureCode values ("Resolved", "Known Error", "Workaround", "Duplicate", "Cancelled")
    string resolutionCategory
    decimal businessImpactCost
    integer affectedUserCount
}

table Problem extends Task {
    string rootCause
    string workaround
    string fixDescription
    list<string> relatedIncidents
    string problemStatement
    string knownErrorId
    string problemCategory values ("Infrastructure", "Application", "Data", "Process", "Third-Party")
    string environment values ("Production", "Staging", "Development", "DR")
    reference relatedChange -> ChangeRequest
    datetime identifiedAt
    datetime fixedAt
    boolean knownErrorPublished default false
}

table ChangeRequest extends Task {
    string changeType default "Normal" values ("Normal", "Standard", "Emergency")
    string riskLevel default "Medium" values ("High", "Medium", "Low")
    string justification
    string implementationPlan
    string rollbackPlan
    datetime plannedStart
    datetime plannedEnd
    string affectedService
    reference cabApproval -> ApprovalRequest
    string changeCategory values ("Hardware", "Software", "Network", "Facility", "Process")
    string environment values ("Production", "Staging", "Development")
    list<string> affectedConfigurationItems
    string testPlan
    string communicationPlan
    boolean requiresDowntime default false
    integer downtimeMinutes
    reference changeManager -> User
    reference implementedBy -> User
    datetime actualStart
    datetime actualEnd
}

table ServiceRequest extends Task {
    string serviceType
    string fulfillmentInstructions
    reference serviceOffering -> ServiceOffering
    json requestDetails
    decimal cost
    string requestType values ("Information", "Provision", "Move", "Access", "Retire")
    reference requestedFor -> User
    datetime requestedAt
    datetime expectedDelivery
    datetime deliveredAt
    string fulfillmentStatus values ("Pending", "InProgress", "PartiallyFulfilled", "Fulfilled", "Cancelled")
    list<string> fulfillmentTasks
}

table KnowledgeArticle {
    string number required unique
    string title required
    string content required
    string category
    list<string> tags
    string status default "Draft" values ("Draft", "Published", "Retired", "Archived")
    reference author -> User
    integer viewCount default 0
    integer helpfulCount default 0
    integer notHelpfulCount default 0
    boolean featured default false
    datetime publishedAt
    datetime retiredAt
    list<string> relatedIncidents
    list<string> relatedProblems
    list<AttachmentInfo> attachments
}

table ConfigurationItem {
    string ciId required unique
    string name required
    string class values ("Hardware", "Software", "Network", "Database", "Application", "Service", "Document", "Facility")
    string status default "Operational" values ("Operational", "Degraded", "Down", "Maintenance", "Retired")
    string environment values ("Production", "Staging", "Development", "Test", "DR")
    reference owner -> User
    reference supportGroup -> Group
    string manufacturer
    string model
    string serialNumber
    string version
    string location
    json attributes
    datetime installedAt
    datetime warrantyExpiration
    datetime endOfLife
    reference parentCi -> ConfigurationItem
    list<string> relatedCis
}

// ---------------------------------------------------------------------------
// Workflows
// ---------------------------------------------------------------------------

workflow IncidentLifecycle {
    state New { label { en: "New" } }
    state Assigned { label { en: "Assigned" } }
    state InProgress { label { en: "In Progress" } }
    state Resolved { label { en: "Resolved" } }
    state Closed { label { en: "Closed" } }
    state AwaitingCaller { label { en: "Awaiting Caller" } }
    state AwaitingVendor { label { en: "Awaiting Vendor" } }
    state AwaitingEvidence { label { en: "Awaiting Evidence" } }

    transition New -> Assigned on AssignEvent
    transition Assigned -> InProgress on StartWorkEvent
    transition InProgress -> AwaitingCaller on NeedInfoEvent
    transition InProgress -> AwaitingVendor on EscalateToVendorEvent
    transition InProgress -> AwaitingEvidence on EvidenceRequestEvent
    transition AwaitingCaller -> InProgress on InfoReceived
    transition AwaitingVendor -> InProgress on VendorUpdateReceived
    transition AwaitingEvidence -> InProgress on EvidenceReceived
    transition InProgress -> Resolved on ResolveEvent
    transition Resolved -> Closed on CloseEvent
    transition Resolved -> InProgress on ReopenEvent

    on enter AwaitingCaller {
        notify {
            channel "email"
            recipient current.caller
            template "incident_awaiting_caller"
        }
    }

    on enter Resolved {
        notify {
            channel "email"
            recipient current.caller
            template "incident_resolved"
        }
    }
}

workflow ChangeApprovalWorkflow {
    state Draft
    state Submitted
    state CABReview
    state Approved
    state Rejected
    state Implementing
    state Completed
    state Closed

    transition Draft -> Submitted on SubmitForReview
    transition Submitted -> CABReview guard riskLevel == "High"
    transition Submitted -> Approved guard riskLevel != "High"
    transition CABReview -> Approved on ApprovalGranted
    transition CABReview -> Rejected on ApprovalDenied
    transition Approved -> Implementing on ImplementationStarted
    transition Implementing -> Completed on ImplementationFinished
    transition Completed -> Closed on CloseChange
    transition Rejected -> Draft on ReworkRequested

    on enter CABReview {
        notify {
            channel "email"
            recipient group("CAB")
            template "change_cab_review"
        }
    }

    on exit Implementing {
        enforce current.actualEnd != null
    }
}

workflow ProblemLifecycle {
    state New
    state Investigation
    state KnownError
    state FixInProgress
    state Resolved
    state Closed

    transition New -> Investigation on StartInvestigation
    transition Investigation -> KnownError on IdentifyKnownError
    transition Investigation -> FixInProgress on StartFix
    transition KnownError -> FixInProgress on StartFix
    transition FixInProgress -> Resolved on DeployFix
    transition Resolved -> Closed on CloseProblem
    transition Investigation -> Closed on CancelInvestigation
}

// ---------------------------------------------------------------------------
// Business Rules
// ---------------------------------------------------------------------------

rule PriorityImpactRule {
    trigger before insert, before update on Incident
    when current.priority == "P1"
    then {
        set current.impact = "High"
        set current.urgency = "High"
    }
}

rule AutoCloseResolvedIncidents {
    trigger before update on Incident
    when current.state == "Resolved" && previous.resolvedAt != null && daysBetween(previous.resolvedAt, now()) > 7
    then {
        set current.state = "Closed"
        set current.closedAt = now()
    }
}

rule MajorIncidentCheck {
    trigger before insert, before update on Incident
    when current.priority == "P1" && current.impact == "High"
    then {
        set current.majorIncident = true
    }
}

rule EmergencyChangeEscalation {
    trigger before insert on ChangeRequest
    when current.changeType == "Emergency" && current.riskLevel == "High"
    then {
        addNotify {
            channel "email"
            recipient group("EmergencyChangeBoard")
            template "emergency_change_escalation"
            priority "P1"
        }
    }
}

rule StandardChangeRisk {
    trigger before insert on ChangeRequest
    when current.changeType == "Standard"
    then {
        set current.riskLevel = "Low"
    }
}

rule PreventResolutionWithoutClosureCode {
    trigger before update on Incident
    when current.state == "Resolved" && current.closureCode == null
    then {
        abort "Resolution requires a closure code"
    }
}

rule UpdateBusinessImpactCost {
    trigger after update on Incident
    when current.severity != previous.severity || current.priority != previous.priority
    then {
        // Recalculate business impact cost based on affected users and severity
    }
}

// ---------------------------------------------------------------------------
// Service Level Agreements
// ---------------------------------------------------------------------------

sla IncidentResolutionSla {
    table Incident
    condition state not in ("Resolved", "Closed")
    field resolvedAt
    target {
        P1: 4 hours
        P2: 8 hours
        P3: 24 hours
        P4: 72 hours
    }
    warning at 75 percent
    pause when state == "AwaitingCaller" || state == "AwaitingVendor"
    breach {
        escalateTo group("ServiceDeskLead")
        createTask "SlaBreach" {
            assignedTo current.assignmentGroup
            priority "P1"
        }
    }
}

sla ChangeCompletionSla {
    table ChangeRequest
    condition state not in ("Completed", "Closed", "Rejected")
    field plannedEnd
    target {
        Emergency: 4 hours
        Normal: 7 days
        Standard: 24 hours
    }
    warning at 80 percent
    breach {
        escalateTo group("ChangeManagementOffice")
        notify {
            channel "email"
            recipient current.changeManager
            template "change_sla_breach"
        }
    }
}

sla ProblemResponseSla {
    table Problem
    condition state not in ("Resolved", "Closed")
    field resolvedAt
    target {
        P1: 24 hours
        P2: 72 hours
        P3: 7 days
        P4: 14 days
    }
    warning at 75 percent
    breach {
        escalateTo group("ProblemManagement")
    }
}

sla ServiceRequestFulfillmentSla {
    table ServiceRequest
    condition fulfillmentStatus not in ("Fulfilled", "Cancelled")
    field deliveredAt
    target {
        Information: 4 hours
        Provision: 3 days
        Move: 2 days
        Access: 24 hours
        Retire: 5 days
    }
    warning at 75 percent
    breach {
        escalateTo current.assignmentGroup
    }
}

// ---------------------------------------------------------------------------
// Security Policies
// ---------------------------------------------------------------------------

security IncidentSecurity {
    allow read Incident where true
    allow write Incident where user.hasRole("itil") || user.hasRole("incident_manager")
    allow delete Incident where user.hasRole("admin")
}

security ChangeSecurity {
    allow read ChangeRequest where true
    allow write ChangeRequest where user.hasRole("itil") || user.hasRole("change_manager")
    allow delete ChangeRequest where user.hasRole("admin")
    deny approve ChangeRequest where user.id == current.changeManager.id
}

security ProblemSecurity {
    allow read Problem where true
    allow write Problem where user.hasRole("itil") || user.hasRole("problem_manager")
    allow delete Problem where user.hasRole("admin")
}

security KnowledgeSecurity {
    allow read KnowledgeArticle where current.status == "Published" || user.hasRole("itil") || user.hasRole("knowledge_manager")
    allow write KnowledgeArticle where user.hasRole("knowledge_manager") || (user.hasRole("itil") && user.id == current.author.id)
    allow delete KnowledgeArticle where user.hasRole("admin")
}

security ConfigurationItemSecurity {
    allow read ConfigurationItem where true
    allow write ConfigurationItem where user.hasRole("itil") || user.hasRole("asset_manager")
    allow delete ConfigurationItem where user.hasRole("admin")
}

// ---------------------------------------------------------------------------
// Scheduled Jobs
// ---------------------------------------------------------------------------

job AutoCloseResolvedIncidentsJob {
    schedule "0 */1 * * *"  // Every hour
    condition Incident.state == "Resolved" && daysBetween(Incident.resolvedAt, now()) > 7
    action {
        update Incident {
            set state = "Closed"
            set closedAt = now()
        }
    }
}

job SyncJiraIncidentsJob {
    schedule "0 */15 * * *"  // Every 15 minutes
    action {
        // Sync incidents with Jira via integration
    }
}

job ExpireSlaTimers {
    schedule "0 0 * * *"  // Daily at midnight
    action {
        // Recalculate SLA timers and issue warnings
    }
}
