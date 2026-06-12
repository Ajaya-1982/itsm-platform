// =============================================================================
// ITSM Platform - AI Configuration DSL
// Model definitions, agents, prompt templates, and AI governance
// =============================================================================

// ---------------------------------------------------------------------------
// AI Model Definitions
// ---------------------------------------------------------------------------

model DeepSeekV4 {
    provider "DeepSeek"
    modelId "deepseek-v4"
    description "Primary model for high-precision classification and analysis tasks"
    contextWindow 131072
    maxOutputTokens 16384
    defaultTemperature 0.1
    defaultTopP 0.9
    supportsStreaming true
    supportsFunctionCalling true
    supportsJsonMode true

    rateLimit {
        requestsPerMinute 500
        tokensPerMinute 200000
        concurrentRequests 20
    }

    costPerInputToken 0.00000275   // $2.75 per million input tokens
    costPerOutputToken 0.000011    // $11.00 per million output tokens

    capabilities [
        "classification",
        "summarization",
        "extraction",
        "reasoning",
        "code_generation"
    ]

    // Timeout and retry
    requestTimeoutMs 60000
    maxRetries 3
    retryStrategy "exponential_backoff"

    // Fallback in case of failure
    fallbackModel "Gemma3_27B"

    // Availability zone routing
    regionPreference ["us-east", "us-west", "eu-west"]
}

model Gemma3_27B {
    provider "Google"
    modelId "gemma-3-27b-it"
    description "Efficient model for real-time suggestions and auto-complete tasks"
    contextWindow 8192
    maxOutputTokens 4096
    defaultTemperature 0.3
    defaultTopP 0.95
    supportsStreaming true
    supportsFunctionCalling true
    supportsJsonMode true

    rateLimit {
        requestsPerMinute 2000
        tokensPerMinute 500000
        concurrentRequests 50
    }

    costPerInputToken 0.00000075   // $0.75 per million
    costPerOutputToken 0.000003    // $3.00 per million

    capabilities [
        "suggestion",
        "quick_classification",
        "summarization"
    ]

    requestTimeoutMs 30000
    maxRetries 3
    retryStrategy "exponential_backoff"

    fallbackModel "Qwen3_72B"

    regionPreference ["us-central", "europe-west"]
}

model Qwen3_72B {
    provider "Alibaba"
    modelId "qwen3-72b"
    description "High-capacity model for complex reasoning, risk analysis, and long-form content"
    contextWindow 32768
    maxOutputTokens 8192
    defaultTemperature 0.2
    defaultTopP 0.9
    supportsStreaming true
    supportsFunctionCalling true
    supportsJsonMode true

    rateLimit {
        requestsPerMinute 300
        tokensPerMinute 150000
        concurrentRequests 10
    }

    costPerInputToken 0.0000015    // $1.50 per million
    costPerOutputToken 0.0000055   // $5.50 per million

    capabilities [
        "complex_reasoning",
        "risk_analysis",
        "impact_assessment",
        "plan_evaluation",
        "content_generation"
    ]

    requestTimeoutMs 90000
    maxRetries 2
    retryStrategy "exponential_backoff"

    fallbackModel "DeepSeekV4"

    regionPreference ["us-west", "eu-west"]
}

model DeepSeekEmbeddingV1 {
    provider "DeepSeek"
    modelId "deepseek-embedding-v1"
    description "Text embedding model for semantic search and similarity matching"
    embeddingDimension 4096
    supportsBatchProcessing true
    maxBatchSize 100
    maxInputTokens 8192

    rateLimit {
        requestsPerMinute 1000
        tokensPerMinute 1000000
    }

    costPerInputToken 0.0000001   // $0.10 per million

    capabilities [
        "embedding",
        "semantic_search",
        "similarity"
    ]

    requestTimeoutMs 30000
    maxRetries 3

    fallbackModel null
}

// ---------------------------------------------------------------------------
// Prompt Templates
// ---------------------------------------------------------------------------

prompt incidentClassificationPrompt {
    model "DeepSeekV4"
    temperature 0.1
    maxTokens 512

    systemPrompt """
You are an ITSM incident classification assistant. Your task is to analyze incident
descriptions and classify them into the correct category and subcategory with high
precision. The classification must follow ITIL v4 guidelines.

Available categories:
- Software (subcategories: ApplicationError, Configuration, Performance, UI)
- Hardware (subcategories: Server, Storage, Network, Desktop, Mobile, Peripheral)
- Network (subcategories: Connectivity, Latency, DNS, Firewall, VPN)
- Database (subcategories: Performance, Corruption, Replication, Backup)
- Security (subcategories: Malware, Phishing, UnauthorizedAccess, DataBreach)
- Access (subcategories: PasswordReset, AccountLocked, Permissions, MFA)

Response format (JSON):
{
  "category": "<category>",
  "subcategory": "<subcategory>",
  "confidence": <0.0 to 1.0>,
  "reasoning": "<brief explanation>",
  "suggestedSeverity": "S1" | "S2" | "S3" | "S4",
  "suggestedPriority": "P1" | "P2" | "P3" | "P4"
}
"""

    userPrompt """
Classify the following incident:

Title: {{incident.shortDescription}}
Description: {{incident.description}}
Affected Service: {{incident.affectedService}}
{{#if incident.affectedConfigurationItem}}
Affected CI: {{incident.affectedConfigurationItem}}
{{/if}}
{{#if incident.caller}}
Caller Department: {{incident.caller.department}}
{{/if}}

Return the classification as JSON.
"""
}

prompt resolutionSuggestionPrompt {
    model "DeepSeekV4"
    temperature 0.2
    maxTokens 1024

    systemPrompt """
You are an ITSM resolution suggestion assistant. Based on the incident details and
similar past incidents, suggest the most likely resolution. Consider ITIL v4 best
practices for incident management.

Response format (JSON):
{
  "suggestedResolution": "<detailed resolution steps>",
  "resolutionCategory": "<category>",
  "suggestedClosureCode": "Resolved" | "Known Error" | "Workaround",
  "confidence": <0.0 to 1.0>,
  "similarIncidents": [
    {
      "number": "<ref>",
      "resolution": "<summary>"
    }
  ],
  "estimatedTimeMinutes": <integer>,
  "references": [
    {
      "type": "knowledge_article" | "problem_record" | "known_error",
      "id": "<ref>",
      "title": "<title>",
      "relevance": <0.0 to 1.0>
    }
  ]
}
"""

    userPrompt """
Suggest a resolution for the following incident:

Incident Number: {{incident.number}}
Title: {{incident.shortDescription}}
Description: {{incident.description}}
Category: {{incident.category}} / {{incident.subcategory}}
Severity: {{incident.severity}}
Priority: {{incident.priority}}
Affected Service: {{incident.affectedService}}
{{#if incident.affectedConfigurationItem}}
Affected CI: {{incident.affectedConfigurationItem}}
{{/if}}

{{#if similarResolvedIncidents}}
Similar resolved incidents:
{{#each similarResolvedIncidents}}
- {{number}}: {{resolution}} [{{closureCode}}]
{{/each}}
{{/if}}

Return the resolution suggestion as JSON.
"""
}

prompt changeRiskAssessmentPrompt {
    model "Qwen3_72B"
    temperature 0.1
    maxTokens 1536

    systemPrompt """
You are an ITSM change risk assessment assistant. Your task is to evaluate a proposed
change and provide a comprehensive risk assessment following ITIL v4 change enablement
practices. Consider impact, probability, affected services, implementation complexity,
and rollback feasibility.

Risk levels: Low, Medium, High
Impact areas: ServiceAvailability, DataIntegrity, Security, Compliance, Performance, UserExperience
Probability ratings: VeryLikely, Likely, Possible, Unlikely, Rare

Response format (JSON):
{
  "riskLevel": "Low" | "Medium" | "High",
  "riskScore": <0 to 100>,
  "riskFactors": [
    {
      "area": "<impact area>",
      "risk": "Low" | "Medium" | "High",
      "description": "<explanation>",
      "mitigation": "<suggested mitigation>"
    }
  ],
  "recommendedApproach": "Proceed" | "ProceedWithCaution" | "RequiresAdditionalReview" | "DoNotProceed",
  "suggestedApprovers": ["<approver names or groups>"],
  "requiredConditions": ["<conditions to be met before proceeding>"],
  "rollbackConfidence": <0.0 to 1.0>,
  "estimatedDowntimeMinutes": <integer>,
  "confidence": <0.0 to 1.0>
}
"""

    userPrompt """
Assess the risk of the following change request:

Change Number: {{change.number}}
Change Type: {{change.changeType}}
Description: {{change.description}}
Justification: {{change.justification}}
Affected Service: {{change.affectedService}}
{{#if change.affectedConfigurationItems}}
Affected CIs: {{#each change.affectedConfigurationItems}}{{this}}{{#unless @last}}, {{/unless}}{{/each}}
{{/if}}
Environment: {{change.environment}}
Planned Start: {{change.plannedStart}}
Planned End: {{change.plannedEnd}}
Estimated Downtime: {{change.downtimeMinutes}} minutes
Implementation Plan:
{{change.implementationPlan}}
Rollback Plan:
{{change.rollbackPlan}}
{{#if change.testPlan}}
Test Plan:
{{change.testPlan}}
{{/if}}

Return the risk assessment as JSON.
"""
}

prompt problemRootCausePrompt {
    model "DeepSeekV4"
    temperature 0.1
    maxTokens 1536

    systemPrompt """
You are an ITSM problem management assistant. Analyze the problem details and related
incidents to identify the most likely root cause using structured problem-solving
methodologies (5 Whys, Ishikawa, Kepner-Tregoe). Follow ITIL v4 problem management
practice guidelines.

Response format (JSON):
{
  "rootCauseStatement": "<concise root cause statement>",
  "analysisMethod": "5Whys" | "Ishikawa" | "KepnerTregoe",
  "contributingFactors": [
    {
      "factor": "<description>",
      "category": "People" | "Process" | "Technology" | "External",
      "impactWeight": <0.0 to 1.0>
    }
  ],
  "suggestedWorkaround": "<immediate workaround>",
  "suggestedPermanentFix": "<permanent fix description>",
  "fixComplexity": "Low" | "Medium" | "High",
  "fixEstimatedEffortDays": <integer>,
  "confidence": <0.0 to 1.0>,
  "shouldCreateKnownError": true | false,
  "relatedCategories": ["<categories>"]
}
"""

    userPrompt """
Analyze the root cause for the following problem:

Problem Statement: {{problem.problemStatement}}
{{#if problem.description}}
Description: {{problem.description}}
{{/if}}
{{#if problem.relatedIncidents}}
Related Incidents:
{{#each problem.relatedIncidents}}
- {{this.number}}: {{this.shortDescription}}
{{/each}}
{{/if}}
{{#if problem.environment}}
Environment: {{problem.environment}}
{{/if}}
{{#if problem.problemCategory}}
Category: {{problem.problemCategory}}
{{/if}}

Return the root cause analysis as JSON.
"""
}

prompt knowledgeArticleGenerationPrompt {
    model "Qwen3_72B"
    temperature 0.3
    maxTokens 4096

    systemPrompt """
You are an ITSM knowledge management assistant. Generate a comprehensive knowledge
article based on the provided incident or problem details. The article should follow
ITIL v4 knowledge management practice and be accessible to both IT staff and end users
as appropriate.

Article structure:
1. Title (clear, searchable)
2. Summary (1-2 sentences)
3. Symptoms (what users/IT might observe)
4. Cause (technical root cause if known)
5. Resolution / Workaround (step-by-step)
6. Prevention (if applicable)
7. Related Information (links to related records)

Response format (JSON):
{
  "title": "<article title>",
  "summary": "<1-2 sentence summary>",
  "content": "<full markdown article>",
  "category": "<category>",
  "tags": ["<tag1>", "<tag2>", ...],
  "audience": "IT" | "EndUser" | "Both",
  "articlesToLink": ["<existing article IDs>"],
  "qualityScore": <0.0 to 1.0>,
  "suggestedReviewers": ["<names>"]
}
"""

    userPrompt """
Generate a knowledge article based on the following:

Source Type: {{sourceType}}  // "Incident" or "Problem"
{{#if incident}}
Incident: {{incident.number}} - {{incident.shortDescription}}
Category: {{incident.category}} / {{incident.subcategory}}
Resolution: {{incident.resolution}}
{{/if}}
{{#if problem}}
Problem: {{problem.number}} - {{problem.problemStatement}}
Root Cause: {{problem.rootCause}}
Workaround: {{problem.workaround}}
Fix: {{problem.fixDescription}}
{{/if}}

Return the knowledge article as JSON.
"""
}

prompt sentimentAnalysisPrompt {
    model "Gemma3_27B"
    temperature 0.0
    maxTokens 256

    systemPrompt """
You are a sentiment analysis assistant for ITSM interactions. Analyze the text
and provide the sentiment classification.

Response format (JSON):
{
  "sentiment": "Positive" | "Neutral" | "Negative" | "Frustrated" | "Urgent",
  "score": <0.0 to 1.0>,
  "urgencyIndicators": ["<list of urgent phrases if any>"],
  "requiresManagerAttention": true | false,
  "keyConcerns": ["<list of key user concerns>"],
  "suggestedTone": "Empathetic" | "Professional" | "Urgent" | "Reassuring"
}
"""

    userPrompt """
Analyze the sentiment of the following communication:

{{text}}

Return the sentiment analysis as JSON.
"""
}

prompt requestFulfillmentPrompt {
    model "DeepSeekV4"
    temperature 0.1
    maxTokens 1024

    systemPrompt """
You are an ITSM service request fulfillment assistant. Analyze the service request
and determine the steps needed for fulfillment. Follow ITIL v4 service request
management practice.

Response format (JSON):
{
  "fulfillmentSteps": [
    {
      "sequence": <integer>,
      "step": "<description>",
      "assignTo": "<group name>",
      "estimatedMinutes": <integer>,
      "requiredApprovals": ["<approver roles>"],
      "automated": true | false
    }
  ],
  "totalEstimatedMinutes": <integer>,
  "requiresApproval": true | false,
  "canBeAutomated": true | false,
  "suggestedCatalogItem": "<item name if applicable>"
}
"""

    userPrompt """
Determine fulfillment steps for the following service request:

Request Type: {{request.requestType}}
Service Type: {{request.serviceType}}
Description: {{request.description}}
{{#if request.requestDetails}}
Request Details: {{request.requestDetails}}
{{/if}}
{{#if request.serviceOffering}}
Service Offering: {{request.serviceOffering.name}}
{{/if}}

Return the fulfillment steps as JSON.
"""
}

// ---------------------------------------------------------------------------
// AI Agents
// ---------------------------------------------------------------------------

agent IncidentClassifier {
    label { en: "Incident Classifier Agent" }
    description "Automatically classifies incoming incidents by category, subcategory, severity, and priority"

    model "DeepSeekV4"
    prompt "incidentClassificationPrompt"

    trigger {
        on create of Incident
        condition incident.category == null || incident.subcategory == null
    }

    action {
        // Call the model to classify
        result = model.classify(incident)

        // Apply classification with confidence threshold
        if result.confidence >= 0.7 {
            set incident.category = result.category
            set incident.subcategory = result.subcategory
            set incident.severity = result.suggestedSeverity
            set incident.priority = result.suggestedPriority
            addWorkNote("AI Classified: " + result.reasoning + " (confidence: " + result.confidence + ")")
        } else {
            // Flag for manual classification
            addWorkNote("AI Classification low confidence (" + result.confidence + "). Suggested: " +
                result.category + "/" + result.subcategory + ". Requires manual review.")
        }
    }

    humanInTheLoop {
        enabled true
        condition result.confidence < 0.7
        approvalRequiredBy ["incident_manager"]
        timeoutMinutes 30
        defaultAction "proceed_with_suggestion"
    }
}

agent ResolutionSuggester {
    label { en: "Resolution Suggester Agent" }
    description "Suggests resolutions for open incidents based on similar past incidents and knowledge articles"

    model "DeepSeekV4"
    prompt "resolutionSuggestionPrompt"

    trigger {
        on update of Incident
        condition incident.state == "InProgress" && incident.resolution == null
        debounceMinutes 5  // Don't trigger more than once every 5 minutes per incident
    }

    action {
        // Find similar resolved incidents using embeddings
        similarIncidents = semanticSearch(
            embedding = embed(incident.shortDescription + " " + incident.description),
            table = Incident,
            filter = "state == 'Resolved' OR state == 'Closed'",
            topK = 5,
            minSimilarity = 0.7
        )

        // Call model with similar incidents context
        result = model.suggest(incident, similarIncidents)

        // Add suggestion as work note
        if result.confidence >= 0.6 {
            addWorkNote("AI Resolution Suggestion (confidence: " + result.confidence + "):\n" +
                result.suggestedResolution + "\n\n" +
                "Estimated time: " + result.estimatedTimeMinutes + " minutes\n" +
                "Similar incidents: " + result.similarIncidents.map(i => i.number).join(", "))

            // Link referenced knowledge articles
            for each ref in result.references where ref.type == "knowledge_article" {
                linkToKnowledgeArticle(ref.id)
            }
        }
    }

    humanInTheLoop {
        enabled false  // Suggestion only, no blocking
    }
}

agent ChangeRiskAssessor {
    label { en: "Change Risk Assessor Agent" }
    description "Evaluates change requests for risk and provides assessment before CAB approval"

    model "Qwen3_72B"
    prompt "changeRiskAssessmentPrompt"

    trigger {
        on create of ChangeRequest
        condition changeRequest.riskLevel == null
    }

    action {
        result = model.assess(changeRequest)

        set changeRequest.riskLevel = result.riskLevel

        addWorkNote("AI Risk Assessment (score: " + result.riskScore + "/100):\n" +
            "Overall Risk: " + result.riskLevel + "\n" +
            "Recommendation: " + result.recommendedApproach + "\n" +
            "Rollback Confidence: " + result.rollbackConfidence + "\n\n" +
            "Risk Factors:\n" +
            result.riskFactors.map(rf => "- [" + rf.risk + "] " + rf.area + ": " + rf.description).join("\n") +
            "\n\nRequired Conditions:\n" +
            result.requiredConditions.map(c => "- " + c).join("\n"))

        if result.riskLevel == "High" {
            set changeRequest.changeType = "Emergency"
            notify {
                channel "email"
                recipient group("EmergencyChangeBoard")
                template "high_risk_change_detected"
            }
        }
    }

    humanInTheLoop {
        enabled true
        condition result.riskLevel == "High" || result.recommendedApproach == "DoNotProceed"
        approvalRequiredBy ["change_manager", "service_owner"]
        timeoutMinutes 60
    }
}

agent SentimentMonitor {
    label { en: "Sentiment Monitor Agent" }
    description "Monitors incident and request comments for negative sentiment and alerts managers"

    model "Gemma3_27B"
    prompt "sentimentAnalysisPrompt"

    trigger {
        on comment added on Incident
    }

    action {
        result = model.analyze(comment.text)

        if result.sentiment in ("Negative", "Frustrated", "Urgent") {
            addWorkNote("Sentiment Alert: " + result.sentiment + " (score: " + result.score + ")\n" +
                "Key concerns: " + result.keyConcerns.join(", ") + "\n" +
                "Suggested tone for response: " + result.suggestedTone)

            if result.requiresManagerAttention {
                notify {
                    channel "email"
                    recipient group("ServiceDeskLead")
                    template "negative_sentiment_alert"
                    context {
                        incident = incident.number
                        comment = comment.text
                        sentiment = result.sentiment
                        concerns = result.keyConcerns
                    }
                }
            }
        }
    }

    humanInTheLoop {
        enabled false
    }
}

agent ProblemAnalyzer {
    label { en: "Problem Analyzer Agent" }
    description "Analyzes problem records and related incidents to determine root cause"

    model "DeepSeekV4"
    prompt "problemRootCausePrompt"

    trigger {
        on create of Problem
        condition problem.rootCause == null
    }

    action {
        // Collect all related incident details
        relatedIncidents = problem.relatedIncidents.map(id => find Incident where number == id)

        result = model.analyze(problem, relatedIncidents)

        set problem.rootCause = result.rootCauseStatement
        set problem.workaround = result.suggestedWorkaround
        set problem.fixDescription = result.suggestedPermanentFix

        addWorkNote("AI Root Cause Analysis (confidence: " + result.confidence + "):\n" +
            "Method: " + result.analysisMethod + "\n" +
            "Root Cause: " + result.rootCauseStatement + "\n\n" +
            "Contributing Factors:\n" +
            result.contributingFactors.map(cf => "- [" + cf.category + "] " + cf.factor + " (weight: " + cf.impactWeight + ")").join("\n") +
            "\n\nFix Complexity: " + result.fixComplexity +
            " | Estimated Effort: " + result.fixEstimatedEffortDays + " days")

        if result.shouldCreateKnownError {
            createProblem {
                set knownErrorId = generateKnownErrorId()
                set knownErrorPublished = true
            }
        }
    }

    humanInTheLoop {
        enabled true
        condition result.confidence < 0.5
        approvalRequiredBy ["problem_manager"]
        timeoutMinutes 120
    }
}

agent KnowledgeArticleGenerator {
    label { en: "Knowledge Article Generator Agent" }
    description "Generates knowledge articles from resolved incidents and problems"

    model "Qwen3_72B"
    prompt "knowledgeArticleGenerationPrompt"

    trigger {
        on update of Incident
        condition incident.state == "Resolved" && incident.closureCode == "Resolved"
    }

    action {
        result = model.generate({
            sourceType: "Incident",
            incident: incident
        })

        if result.qualityScore >= 0.7 {
            draftArticle = create KnowledgeArticle {
                set title = result.title
                set content = result.content
                set category = result.category
                set tags = result.tags
                set status = "Draft"
                set author = systemAuthor
                set relatedIncidents = [incident.number]
            }

            notify {
                channel "email"
                recipient group("KnowledgeManagement")
                template "knowledge_article_draft_ready"
                context {
                    articleId = draftArticle.number
                    title = result.title
                    qualityScore = result.qualityScore
                    suggestedReviewers = result.suggestedReviewers
                }
            }
        }
    }

    humanInTheLoop {
        enabled true
        condition true  // Always requires human review before publishing
        approvalRequiredBy ["knowledge_manager"]
        timeoutMinutes 0  // No timeout — wait indefinitely
        defaultAction "keep_draft"  // Keep as draft until reviewed
    }
}

agent RequestFulfillmentPlanner {
    label { en: "Request Fulfillment Planner Agent" }
    description "Plans the fulfillment steps for service requests"

    model "DeepSeekV4"
    prompt "requestFulfillmentPrompt"

    trigger {
        on create of ServiceRequest
        condition serviceRequest.fulfillmentTasks == null || serviceRequest.fulfillmentTasks.length == 0
    }

    action {
        result = model.plan(request)

        set request.fulfillmentTasks = result.fulfillmentSteps.map(s => s.step)
        set request.expectedDelivery = now() + duration(result.totalEstimatedMinutes, "minutes")

        if result.requiresApproval {
            create ApprovalRequest {
                set approvalType = "Financial"
                set relatedRecord = request
            }
        }

        // Create individual fulfillment task records
        for each step in result.fulfillmentSteps {
            if !step.automated {
                createTask "FulfillmentTask" {
                    set shortDescription = step.step
                    set assignmentGroup = find Group where name == step.assignTo
                    set priority = "P3"
                }
            } else {
                // Trigger automated fulfillment
                triggerAutomation(step.step)
            }
        }

        addWorkNote("AI Fulfillment Plan:\n" +
            result.fulfillmentSteps.map(s => s.sequence + ". [" + (s.automated ? "AUTO" : "MANUAL") + "] " + s.step + " (est. " + s.estimatedMinutes + " min, assign to " + s.assignTo + ")").join("\n") +
            "\n\nTotal estimated: " + result.totalEstimatedMinutes + " minutes" +
            "\nRequires approval: " + result.requiresApproval)
    }

    humanInTheLoop {
        enabled false
    }
}

// ---------------------------------------------------------------------------
// AI Governance Configuration
// ---------------------------------------------------------------------------

config AIGovernance {
    // Global settings
    defaultModel "DeepSeekV4"
    embeddingModel "DeepSeekEmbeddingV1"

    // Human-in-the-loop defaults
    defaultHumanReviewTimeoutMinutes 60
    defaultHumanApprovers ["ai_governance_admin"]

    // Audit and logging
    logAllModelCalls true
    logPromptsAndResponses true
    logTokenUsage true
    auditLogRetentionDays 90

    // Bias and fairness
    fairnessMonitoringEnabled true
    biasDetectionThreshold 0.8

    // Cost controls
    maxDailyCostUSD 500
    maxMonthlyCostUSD 10000
    costAlertsEnabled true
    costAlertThresholds [50, 75, 90]  // Alert at 50%, 75%, 90% of budget
    costAlertRecipients ["ai_governance_admin", "finance"]

    // Safety and guardrails
    contentFilteringEnabled true
    piiDetectionEnabled true
    piiAction "redact"  // "redact", "block", "log"

    // Model routing rules
    routingRules {
        rule "ClassificationToDeepSeek" {
            when operation in ("classification", "extraction")
            routeTo "DeepSeekV4"
        }
        rule "QuickTasksToGemma" {
            when operation in ("suggestion", "quick_classification", "sentiment")
            routeTo "Gemma3_27B"
        }
        rule "ComplexAnalysisToQwen" {
            when operation in ("complex_reasoning", "risk_analysis", "content_generation")
            routeTo "Qwen3_72B"
        }
    }

    // Agent health monitoring
    healthCheck {
        interval "5 minutes"
        metrics ["response_time", "error_rate", "token_usage", "confidence_distribution"]
        alertOnErrorRate > 0.05
        alertOnAvgLatency > 10000  // milliseconds
        alertRecipients ["platform_engineering", "ai_governance_admin"]
    }

    // Prompt versioning
    promptVersionControl true
    promptReviewRequired true

    // Usage statistics
    usageTracking {
        trackByModel true
        trackByAgent true
        trackByDepartment true
        trackByOperation true
        aggregationWindows ["hourly", "daily", "weekly", "monthly"]
    }
}

// ---------------------------------------------------------------------------
// AI Health Dashboard Config
// ---------------------------------------------------------------------------

dashboard AIDashboard {
    title "AI Operations Dashboard"

    widgets {
        widget "modelUsage" {
            type "bar_chart"
            title "Model Usage (last 24h)"
            metric "token_usage"
            groupBy "model"
            timespan "24 hours"
            refreshInterval "5 minutes"
        }

        widget "agentActivity" {
            type "table"
            title "Agent Activity"
            columns ["agent_name", "calls_last_hour", "avg_confidence", "error_rate", "human_review_rate"]
            sort "calls_last_hour" descending
            refreshInterval "1 minute"
        }

        widget "costTracker" {
            type "gauge"
            title "Monthly AI Cost"
            metric "cost_usd"
            max 10000
            thresholds [5000, 7500, 9000]
            colors ["#4caf50", "#ff9800", "#f44336"]
            refreshInterval "5 minutes"
        }

        widget "confidenceDistribution" {
            type "histogram"
            title "Confidence Score Distribution"
            metric "confidence"
            buckets [0.1, 0.3, 0.5, 0.7, 0.8, 0.9, 0.95]
            timespan "7 days"
            refreshInterval "1 hour"
        }

        widget "humanReviewQueue" {
            type "counter"
            title "Pending Human Reviews"
            metric "pending_reviews"
            refreshInterval "1 minute"
        }

        widget "errorRate" {
            type "line_chart"
            title "Error Rate (24h)"
            metric "error_rate"
            groupBy "model"
            timespan "24 hours"
            refreshInterval "5 minutes"
        }

        widget "latencyPercentiles" {
            type "stat_card"
            title "Response Latency (ms)"
            metrics ["p50", "p95", "p99"]
            groupBy "model"
            refreshInterval "5 minutes"
        }
    }
}
