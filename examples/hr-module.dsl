// =============================================================================
// ITSM Platform - HR Module DSL
// Employee lifecycle management, office locations, leave, and asset tracking
// =============================================================================

// ---------------------------------------------------------------------------
// Value Types
// ---------------------------------------------------------------------------

type EmergencyContact {
    string name required
    string relationship required
    string phone required
    string alternatePhone
    string email
    integer priority default 1
}

type Dependent {
    string name required
    string relationship values ("Spouse", "Child", "Domestic Partner", "Other")
    date dateOfBirth
    boolean coveredByBenefits default false
}

type Education {
    string institution required
    string degree
    string fieldOfStudy
    integer graduationYear
    string gpa
}

type WorkExperience {
    string company required
    string title required
    date startDate required
    date endDate
    string description
    boolean isCurrent default false
}

type Certification {
    string name required
    string issuingOrganization
    date issuedAt
    date expiresAt
    string credentialId
    boolean isActive
}

type SalaryHistory {
    decimal amount required
    string currency default "USD"
    date effectiveDate required
    string reason values ("Hire", "Promotion", "CostOfLiving", "Merit", "Equity", "Transfer", "Reduction")
    reference approvedBy -> User
    datetime createdAt
}

type PerformanceReview {
    string period required  // e.g. "2026-Q2"
    string rating values ("Exceeds", "Meets", "Below", "NeedsImprovement")
    string reviewerComments
    string employeeComments
    integer overallScore range (1, 5)
    list<string> strengths
    list<string> improvements
    reference reviewer -> User
    datetime reviewedAt
}

// ---------------------------------------------------------------------------
// Core HR Tables
// ---------------------------------------------------------------------------

table Employee {
    string employeeId required unique
    string firstName required
    string lastName required
    string email required unique
    string workEmail
    string phone
    string mobilePhone
    date dateOfBirth
    string gender values ("Male", "Female", "NonBinary", "PreferNotToSay")
    string maritalStatus values ("Single", "Married", "Divorced", "Widowed", "DomesticPartner", "Separated")
    string nationality
    string ssn encrypted
    string taxId
    ContactInfo personalContact
    Address homeAddress required
    Address mailingAddress
    string employmentType values ("FullTime", "PartTime", "Contract", "Temporary", "Intern", "Consultant")
    string employmentStatus default "Active" values ("Active", "OnLeave", "Terminated", "Retired", "PendingOnboarding", "Suspended")
    string jobTitle required
    string department required
    string division
    string costCenter
    string employeeLevel
    string employeeGrade
    date hireDate required
    date terminationDate
    string terminationReason values ("Voluntary", "Involuntary", "Retirement", "EndOfContract", "Death", "Other")
    string terminationType values ("Resignation", "Layoff", "Misconduct", "Performance", "Reorg")
    reference directManager -> Employee
    reference dottedLineManager -> Employee
    reference hrPartner -> Employee
    reference officeLocation -> Office
    string workArrangement values ("OnSite", "Remote", "Hybrid")
    string shift values ("Day", "Afternoon", "Night", "Rotating")
    decimal currentSalary
    string salaryCurrency default "USD"
    string payFrequency values ("Weekly", "BiWeekly", "SemiMonthly", "Monthly")
    string bankName
    string bankAccountNumber encrypted
    string bankRoutingNumber encrypted
    string emergencyContactName required
    string emergencyContactPhone required
    string emergencyContactRelationship required
    list<EmergencyContact> additionalEmergencyContacts
    list<Dependent> dependents
    list<Education> educationHistory
    list<WorkExperience> workHistory
    list<Certification> certifications
    list<SalaryHistory> salaryHistory
    list<PerformanceReview> performanceReviews
    list<string> skills
    list<string> languages
    json benefitsEnrollment
    boolean requiresVisaSponsorship default false
    string visaType
    date visaExpiration
    string badgeNumber
    date badgeExpiration
    reference equipmentAssigned -> Asset
    string profilePhotoUrl
    string linkedinUrl
    string notes
    datetime createdAt
    datetime updatedAt
    reference userAccount -> User
}

table Office {
    string officeCode required unique
    string name required
    string type values ("Headquarters", "Regional", "Satellite", "Coworking", "RemoteHub")
    Address address required
    string timezone default "America/Chicago"
    integer capacity
    integer currentOccupancy
    string status default "Active" values ("Active", "Closed", "UnderConstruction", "TemporaryClosed")
    string buildingAccessInstructions
    string parkingInstructions
    boolean hasCafeteria default false
    boolean hasGym default false
    boolean hasDaycare default false
    boolean isPetFriendly default false
    boolean wheelchairAccessible default true
    list<string> amenities
    list<string> floorNumbers
    reference officeManager -> Employee
    reference facilitiesContact -> Employee
    string phoneNumber
    string emergencyMeetingPoint
    datetime openedAt
    datetime closedAt
}

table Department {
    string departmentCode required unique
    string name required
    string description
    reference departmentHead -> Employee
    reference departmentAdmin -> Employee
    string costCenter
    reference parentDepartment -> Department
    reference primaryOffice -> Office
    boolean active default true
    integer headcount
    decimal budget
    list<string> functions
}

table Position {
    string positionCode required unique
    string title required
    string description
    string jobFamily
    string jobLevel
    string grade
    string employmentType values ("FullTime", "PartTime", "Contract")
    decimal salaryMin
    decimal salaryMax
    decimal salaryMidpoint
    string currency default "USD"
    reference department -> Department
    reference reportsTo -> Position
    boolean isPeopleManager default false
    boolean isApprover default false
    boolean isCriticalRole default false
    list<string> requiredCertifications
    list<string> preferredSkills
    string status default "Open" values ("Open", "Filled", "OnHold", "Cancelled", "Closed")
    integer numberOfOpenings default 1
    date targetFillDate
    reference hiringManager -> Employee
    reference recruiter -> Employee
}

// ---------------------------------------------------------------------------
// Leave Management
// ---------------------------------------------------------------------------

table LeaveRequest {
    string leaveRequestId required unique
    reference employee -> Employee required
    reference approver -> Employee
    string leaveType values ("Vacation", "Sick", "Personal", "Bereavement", "Maternity", "Paternity", "FMLA", "Military", "JuryDuty", "Unpaid", "Sabbatical", "Other")
    date startDate required
    date endDate required
    decimal totalDays
    boolean includeWeekends default false
    string status default "Pending" values ("Pending", "Approved", "Rejected", "Cancelled", "Taken")
    string reason
    string rejectionReason
    reference delegateTo -> Employee
    list<string> attachments
    datetime submittedAt
    datetime approvedAt
    datetime rejectedAt
    decimal remainingBalanceBefore
    decimal remainingBalanceAfter
    boolean isPaid default true
    string note
}

table LeaveBalance {
    reference employee -> Employee required
    string leaveType required
    string year required  // e.g. "2026"
    decimal totalAllocated required
    decimal used
    decimal pending
    decimal carriedOver
    decimal remaining  // computed: totalAllocated + carriedOver - used - pending
    date carryOverExpiration
}

table LeavePolicy {
    string policyCode required unique
    string leaveType values ("Vacation", "Sick", "Personal", "Bereavement", "Maternity", "Paternity", "FMLA", "Military", "JuryDuty", "Unpaid", "Sabbatical", "Other")
    decimal annualAllocation required
    decimal maxCarryOver
    decimal accrualPerPayPeriod
    string accrualMethod values ("LumpSum", "PerPayPeriod", "PerHoursWorked", "ServiceBased")
    integer maxConsecutiveDays
    boolean requiresApproval default true
    integer noticeDaysRequired
    boolean allowsNegativeBalance default false
    decimal maxNegativeBalance
    string applicableToEmploymentType values ("FullTime", "PartTime", "Contract")
    string applicableToLocation
    integer minimumServiceDays
    decimal hoursWorkedPerUnit  // For PerHoursWorked accrual
    string description
}

table TimeOffCalendar {
    date date required
    string type values ("Holiday", "CompanyEvent", "OfficeClosed")
    string name required
    string description
    reference applicableOffice -> Office
    boolean isPaid default true
    boolean recurringAnnually default false
}

// ---------------------------------------------------------------------------
// Onboarding / Offboarding
// ---------------------------------------------------------------------------

table OnboardingCase {
    string caseId required unique
    reference employee -> Employee required
    string status default "Initiated" values ("Initiated", "PreBoarding", "InProgress", "Completed", "Cancelled")
    date startDate required
    date targetCompletionDate
    string checklistTemplate values ("Standard", "Executive", "Contractor", "Intern", "Remote")
    datetime initiatedAt
    datetime completedAt
    reference onboardingBuddy -> Employee
    reference hrCoordinator -> Employee
    reference hiringManager -> Employee
    list<string> completedTasks
    json customFields
}

table OnboardingTask {
    string taskId required unique
    reference case -> OnboardingCase
    string taskName required
    string category values ("IT", "HR", "Facilities", "Manager", "Payroll", "Compliance", "Training")
    string status default "Pending" values ("Pending", "InProgress", "Completed", "Skipped", "Blocked")
    reference assignedTo -> Employee
    integer sequenceOrder
    integer daysBeforeStart  // when this task should be done relative to start date
    integer daysAfterStart   // when this task should be done relative to start date
    date dueDate
    datetime completedAt
    string completedBy
    boolean isBlocking default false  // prevents further onboarding if not done
    string instructions
    string notes
}

table OffboardingCase {
    string caseId required unique
    reference employee -> Employee required
    string terminationType values ("Voluntary", "Involuntary", "Retirement", "EndOfContract", "Death")
    string terminationReason values ("Resignation", "Layoff", "Misconduct", "Performance", "Reorg")
    date lastWorkingDate required
    date effectiveTerminationDate
    string status default "Initiated" values ("Initiated", "InProgress", "KnowledgeTransfer", "ExitInterview", "Completed", "Cancelled")
    boolean eligibleForRehire default true
    boolean cobraOffered
    decimal severanceAmount
    string severanceDescription
    datetime initiatedAt
    datetime completedAt
    reference hrCoordinator -> Employee
    reference manager -> Employee
    list<string> completedTasks
    json exitInterviewNotes
    json customFields
}

table OffboardingTask {
    string taskId required unique
    reference case -> OffboardingCase
    string taskName required
    string category values ("IT", "HR", "Facilities", "Manager", "Payroll", "Legal", "Security")
    string status default "Pending" values ("Pending", "InProgress", "Completed", "Skipped", "Blocked")
    reference assignedTo -> Employee
    integer sequenceOrder
    date dueDate
    datetime completedAt
    string completedBy
    boolean isBlocking default false
    string instructions
    string notes
}

// ---------------------------------------------------------------------------
// Asset Management
// ---------------------------------------------------------------------------

table Asset {
    string assetTag required unique
    string name required
    string serialNumber
    string assetType values ("Laptop", "Desktop", "Monitor", "Phone", "Tablet", "Printer", "Accessory", "Furniture", "Vehicle", "OtherEquipment")
    string manufacturer
    string model
    string status default "Available" values ("Available", "Assigned", "InRepair", "Lost", "Retired", "Disposed")
    string condition values ("New", "Good", "Fair", "Poor", "Damaged")
    date purchaseDate
    decimal purchasePrice
    string currency default "USD"
    string purchaseOrderNumber
    string warrantyProvider
    date warrantyExpiration
    reference assignedTo -> Employee
    date assignedAt
    date expectedReturnDate
    date returnedAt
    string returnCondition
    reference officeLocation -> Office
    string department
    string macAddress
    string ipAddress
    string operatingSystem
    string assetOwner values ("Company", "Employee")
    string notes
    list<string> accessories
    json specifications
    list<AttachmentInfo> documents
    datetime createdAt
    datetime updatedAt
}

table AssetMaintenance {
    string maintenanceId required unique
    reference asset -> Asset required
    string maintenanceType values ("Preventive", "Corrective", "Upgrade", "Inspection", "Calibration")
    string description required
    string status default "Scheduled" values ("Scheduled", "InProgress", "Completed", "Cancelled")
    string priority values ("High", "Medium", "Low")
    date scheduledDate
    date completedDate
    reference performedBy -> Employee
    reference vendor
    decimal cost
    string notes
    integer maintenanceIntervalDays
    date nextMaintenanceDate
}

table AssetAssignment {
    string assignmentId required unique
    reference asset -> Asset required
    reference employee -> Employee required
    reference assignedBy -> Employee
    date assignedAt required
    date expectedReturnDate
    date returnedAt
    string conditionOnAssignment values ("New", "Good", "Fair", "Poor")
    string conditionOnReturn values ("New", "Good", "Fair", "Poor", "Damaged")
    boolean agreementSigned default false
    string notes
}

// ---------------------------------------------------------------------------
// Workflows
// ---------------------------------------------------------------------------

workflow OnboardingWorkflow {
    state Initiated
    state PreBoarding
    state IT_Setup
    state Facilities_Setup
    state HR_Setup
    state Manager_Setup
    state FirstDay
    state FirstWeek
    state Completed
    state Cancelled

    transition Initiated -> PreBoarding on StartPreBoarding
    transition PreBoarding -> IT_Setup on TriggerITSetup
    transition PreBoarding -> Facilities_Setup on TriggerFacilitiesSetup
    transition PreBoarding -> HR_Setup on TriggerHRSetup
    transition IT_Setup -> Manager_Setup on ITComplete
    transition Facilities_Setup -> Manager_Setup on FacilitiesComplete
    transition HR_Setup -> Manager_Setup on HRComplete
    transition Manager_Setup -> FirstDay on PreBoardingComplete
    transition FirstDay -> FirstWeek on FirstDayComplete
    transition FirstWeek -> Completed on OnboardingComplete
    transition Initiated -> Cancelled on CancelOnboarding
    transition PreBoarding -> Cancelled on CancelOnboarding
    transition IT_Setup -> Cancelled on CancelOnboarding
    transition Facilities_Setup -> Cancelled on CancelOnboarding
    transition HR_Setup -> Cancelled on CancelOnboarding

    on enter IT_Setup {
        createTask "ITOnboarding" {
            assignedTo group("ITSupport")
            priority "P2"
        }
    }

    on enter FirstDay {
        notify {
            channel "email"
            recipient current.employee.workEmail
            template "welcome_first_day"
        }
    }
}

workflow OffboardingWorkflow {
    state Initiated
    state IT_Offboarding
    state HR_Processing
    state KnowledgeTransfer
    state ExitInterview
    state FinalPayroll
    state Completed
    state Cancelled

    transition Initiated -> IT_Offboarding on StartOffboarding
    transition IT_Offboarding -> HR_Processing on ITOffboardingComplete
    transition HR_Processing -> KnowledgeTransfer on HRProcessingStarted
    transition KnowledgeTransfer -> ExitInterview on KnowledgeTransferComplete
    transition ExitInterview -> FinalPayroll on ExitInterviewComplete
    transition FinalPayroll -> Completed on PayrollFinalized
    transition Initiated -> Cancelled on CancelOffboarding
    transition IT_Offboarding -> Cancelled on CancelOffboarding

    on enter IT_Offboarding {
        createTask "RevokeAccess" {
            assignedTo group("ITSecurity")
            priority "P1"
        }
        createTask "CollectEquipment" {
            assignedTo group("ITSupport")
            priority "P2"
        }
    }

    on enter FinalPayroll {
        createTask "FinalPayrollProcessing" {
            assignedTo group("Payroll")
            priority "P1"
        }
    }
}

workflow LeaveApprovalWorkflow {
    state Submitted
    state ManagerReview
    state HRReview
    state Approved
    state Rejected
    state Cancelled

    transition Submitted -> ManagerReview on SubmitForApproval
    transition ManagerReview -> Approved guard current.leaveType not in ("FMLA", "Sabbatical") on ManagerApproved
    transition ManagerReview -> HRReview guard current.leaveType in ("FMLA", "Sabbatical") on ManagerApproved
    transition ManagerReview -> Rejected on ManagerRejected
    transition HRReview -> Approved on HRApproved
    transition HRReview -> Rejected on HRRejected
    transition Submitted -> Cancelled on EmployeeCancelled
    transition ManagerReview -> Cancelled on EmployeeCancelled

    on enter HRReview {
        notify {
            channel "email"
            recipient group("HRPartners")
            template "leave_hr_review"
        }
    }

    on enter Approved {
        notify {
            channel "email"
            recipient current.employee.email
            template "leave_approved"
        }
    }

    on enter Rejected {
        notify {
            channel "email"
            recipient current.employee.email
            template "leave_rejected"
        }
    }
}

// ---------------------------------------------------------------------------
// Business Rules
// ---------------------------------------------------------------------------

rule LeaveBalanceCheck {
    trigger before insert on LeaveRequest
    when current.totalDays > fetch LeaveBalance where employee == current.employee && leaveType == current.leaveType && year == year(now()) .remaining
    then {
        abort "Insufficient leave balance"
    }
}

rule AutoApproveShortLeave {
    trigger before update on LeaveRequest
    when current.totalDays <= 2 && current.leaveType == "Sick"
    then {
        set current.status = "Approved"
        set current.approvedAt = now()
    }
}

rule UpdateLeaveBalanceOnApproval {
    trigger after update on LeaveRequest
    when current.status == "Approved" && previous.status != "Approved"
    then {
        update LeaveBalance {
            set used = used + current.totalDays
            set pending = pending - current.totalDays
        } where employee == current.employee && leaveType == current.leaveType && year == year(now())
    }
}

rule DeductLeaveOnRequest {
    trigger after insert on LeaveRequest
    then {
        update LeaveBalance {
            set pending = pending + current.totalDays
        } where employee == current.employee && leaveType == current.leaveType && year == year(now())
    }
}

rule AssetReturnCheck {
    trigger before update on OffboardingTask
    when current.category == "IT" && current.status == "Completed"
    then {
        // Verify all assets are returned before completing IT offboarding
    }
}

rule UpdateAssetStatusOnAssignment {
    trigger after insert on AssetAssignment
    then {
        update Asset {
            set status = "Assigned"
            set assignedTo = current.employee
            set assignedAt = current.assignedAt
        } where assetTag == current.asset.assetTag
    }
}

rule UpdateAssetStatusOnReturn {
    trigger after update on AssetAssignment
    when current.returnedAt != null && previous.returnedAt == null
    then {
        update Asset {
            set status = "Available"
            set assignedTo = null
            set assignedAt = null
            set returnedAt = current.returnedAt
            set returnCondition = current.conditionOnReturn
        } where assetTag == current.asset.assetTag
    }
}

rule EmployeeOffboardingCleanup {
    trigger after update on Employee
    when current.employmentStatus == "Terminated" && previous.employmentStatus != "Terminated"
    then {
        // Trigger offboarding case creation and disable user account
    }
}

rule PreventRehireBlock {
    trigger before insert on Employee
    when exists (select from Employee where ssn == current.ssn && employmentStatus == "Terminated" && eligibleForRehire == false)
    then {
        abort "This individual is marked as ineligible for rehire"
    }
}

rule WarnVisaExpiration {
    trigger before update on Employee
    when current.requiresVisaSponsorship && daysBetween(now(), current.visaExpiration) <= 90 && daysBetween(now(), current.visaExpiration) > 0
    then {
        notify {
            channel "email"
            recipient group("ImmigrationTeam")
            template "visa_expiration_warning"
        }
    }
}

// ---------------------------------------------------------------------------
// Service Level Agreements
// ---------------------------------------------------------------------------

sla OnboardingSla {
    table OnboardingCase
    condition status not in ("Completed", "Cancelled")
    field completedAt
    target {
        Standard: 5 days
        Executive: 10 days
        Intern: 3 days
        Remote: 7 days
        Contractor: 3 days
    }
    warning at 80 percent
    breach {
        escalateTo group("HROperations")
        notify {
            channel "email"
            recipient current.hrCoordinator.email
            template "onboarding_sla_breach"
        }
    }
}

sla OffboardingSla {
    table OffboardingCase
    condition status not in ("Completed", "Cancelled")
    field completedAt
    target {
        Involuntary: 1 day
        Voluntary: 5 days
        Retirement: 10 days
        EndOfContract: 5 days
        Death: 3 days
    }
    warning at 75 percent
    breach {
        escalateTo group("HROperations")
    }
}

sla LeaveApprovalSla {
    table LeaveRequest
    condition status == "Pending"
    field approvedAt
    target {
        Vacation: 3 days
        Sick: 24 hours
        FMLA: 5 days
        Bereavement: 4 hours
        Other: 3 days
    }
    warning at 75 percent
    breach {
        escalateTo group("HRPartners")
    }
}

sla AssetMaintenanceSla {
    table AssetMaintenance
    condition status in ("Scheduled", "InProgress")
    field completedDate
    target {
        Preventive: 7 days
        Corrective: 2 days
        Upgrade: 5 days
        Inspection: 3 days
        Calibration: 5 days
    }
    warning at 80 percent
    breach {
        escalateTo group("FacilitiesManagement")
    }
}

// ---------------------------------------------------------------------------
// Security Policies
// ---------------------------------------------------------------------------

security EmployeeSecurity {
    allow read Employee where
        user.hasRole("hr_admin") ||
        user.hasRole("hr_manager") ||
        user.id == current.userAccount.id ||
        (user.hasRole("manager") && current.directManager.userAccount.id == user.id) ||
        (user.hasRole("recruiter") && current.employmentStatus == "PendingOnboarding")
    allow write Employee where
        user.hasRole("hr_admin") ||
        (user.hasRole("hr_manager") && current.department == user.department)
    allow delete Employee where user.hasRole("hr_admin")
    mask ssn, bankAccountNumber, bankRoutingNumber where !user.hasRole("hr_admin")
}

security SalarySecurity {
    allow read Employee.currentSalary where
        user.hasRole("hr_admin") ||
        user.hasRole("compensation") ||
        user.id == current.directManager.userAccount.id
    allow write Employee.currentSalary where
        user.hasRole("hr_admin") ||
        user.hasRole("compensation")
}

security LeaveSecurity {
    allow read LeaveRequest where
        user.hasRole("hr_admin") ||
        user.hasRole("hr_manager") ||
        user.id == current.employee.userAccount.id ||
        user.id == current.approver.userAccount.id
    allow write LeaveRequest where
        user.hasRole("hr_admin") ||
        user.id == current.employee.userAccount.id ||  // employee can create/cancel their own
        (user.id == current.approver.userAccount.id && current.status in ("Pending", "ManagerReview"))
    allow delete LeaveRequest where user.hasRole("hr_admin")
}

security AssetSecurity {
    allow read Asset where
        user.hasRole("hr_admin") ||
        user.hasRole("it_admin") ||
        user.hasRole("asset_manager") ||
        user.id == current.assignedTo.userAccount.id
    allow write Asset where
        user.hasRole("hr_admin") ||
        user.hasRole("asset_manager")
    allow delete Asset where user.hasRole("hr_admin")
}

// ---------------------------------------------------------------------------
// Scheduled Jobs
// ---------------------------------------------------------------------------

job DailyLeaveAccrualJob {
    schedule "0 0 * * *"  // Daily at midnight
    action {
        // Accrue leave balances based on LeavePolicy.accrualMethod
        // For LumpSum: do nothing (handled annually)
        // For PerPayPeriod: accrue on payday (handled by separate job)
        // For PerHoursWorked: calculate based on hours worked in prior period
        // For ServiceBased: check service milestones
    }
}

job VisaExpirationCheckJob {
    schedule "0 6 * * *"  // Daily at 6 AM
    condition Employee.requiresVisaSponsorship == true &&
        daysBetween(now(), Employee.visaExpiration) <= 90 &&
        daysBetween(now(), Employee.visaExpiration) > 0
    action {
        notify {
            channel "email"
            recipient group("ImmigrationTeam")
            template "visa_expiration_warning"
        }
    }
}

job AssetMaintenanceDueJob {
    schedule "0 7 * * *"  // Daily at 7 AM
    condition Asset.status == "Assigned" &&
        AssetMaintenance.nextMaintenanceDate != null &&
        daysBetween(now(), AssetMaintenance.nextMaintenanceDate) <= 7
    action {
        notify {
            channel "email"
            recipient group("FacilitiesManagement")
            template "asset_maintenance_due"
        }
    }
}

job LeaveBalanceResetJob {
    schedule "0 0 1 1 *"  // January 1st at midnight
    action {
        // Reset annual leave balances, handle carry-over
        insert into LeaveBalance {
            set year = year(now())
            set totalAllocated = fetch LeavePolicy where leaveType == current.leaveType .annualAllocation
        } for each LeavePolicy
    }
}

job PendingOnboardingReminderJob {
    schedule "0 8 * * 1-5"  // 8 AM weekdays
    condition OnboardingCase.status == "Initiated" && daysBetween(now(), OnboardingCase.startDate) <= 3
    action {
        notify {
            channel "email"
            recipient current.hrCoordinator.email
            template "onboarding_reminder"
        }
    }
}

job WorkAnniversaryCheckJob {
    schedule "0 8 * * *"  // Daily at 8 AM
    condition Employee.employmentStatus == "Active" &&
        month(Employee.hireDate) == month(now()) &&
        day(Employee.hireDate) == day(now())
    action {
        notify {
            channel "email"
            recipient current.directManager.workEmail
            template "work_anniversary"
        }
    }
}
