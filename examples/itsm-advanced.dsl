// =============================================================================
// Advanced ITSM Patterns
// =============================================================================

// ── Risk Management ──
table Risk {
    string riskName;
    string category;
    integer inherentLikelihood range (1,5);
    integer inherentImpact range (1,5);
    string inherentRiskLevel;  // Calculated by rule
    integer residualLikelihood range (1,5);
    integer residualImpact range (1,5);
    string residualRiskLevel;  // Calculated by rule
    string controls;
    choice treatmentOption values ("Avoid","Transfer","Mitigate","Accept");
    reference riskOwner -> User;
    reference relatedService -> Service;
}

rule CalculateRiskLevels {
    table Risk;
    trigger BEFORE_INSERT;
    when true;
    then {
        RUN_SCRIPT """
            risk.inherentRiskLevel = risk.inherentLikelihood * risk.inherentImpact >= 15
                ? 'Critical' : risk.inherentLikelihood * risk.inherentImpact >= 10
                ? 'High' : risk.inherentLikelihood * risk.inherentImpact >= 5
                ? 'Medium' : 'Low';
            risk.residualRiskLevel = risk.residualLikelihood * risk.residualImpact >= 15
                ? 'Critical' : risk.residualLikelihood * risk.residualImpact >= 10
                ? 'High' : risk.residualLikelihood * risk.residualImpact >= 5
                ? 'Medium' : 'Low';
        """;
    }
}

// ── Release Management ──
table Release {
    string releaseName;
    string version;
    choice type values ("Major","Minor","Emergency");
    string status;  // Planning→Building→Testing→Approved→Deploying→Deployed
    list<reference:ChangeRequest> changes;
    list<ReleasePackage> releasePackages;
    string deploymentPlan;
    string rollbackPlan;
}

workflow ReleaseLifecycle {
    state Planning type INITIAL;
    state Building;
    state Testing;
    state CABReview;
    state Approved;
    state Deploying;
    state Deployed type FINAL;

    transition Planning -> Building on StartBuild;
    transition Building -> Testing on BuildComplete;
    transition Testing -> CABReview on TestsPassed;
    transition CABReview -> Approved on CABApproved;
    transition CABReview -> Building on CABRejected;
    transition Approved -> Deploying on Deploy;
    transition Deploying -> Deployed on DeployComplete;
    transition Deploying -> Building on DeployFailed;
}

// ── External Integrations ──
externalFunction callJiraApi {
    type REST;
    config {
        baseUrl "https://jira.company.com/rest/api/2";
        auth {
            type BASIC;
            credentials from vault "jira-credentials";
        }
    }
    function createIssue {
        method POST;
        path "/issue";
        body {
            fields {
                project { key "${projectKey}"; }
                summary "${summary}";
                description "${description}";
                issuetype { name "${issueType}"; }
            }
        }
    }
}

externalFunction callSlackWebhook {
    type WEBHOOK;
    config {
        url "https://hooks.slack.com/services/${slackWebhookPath}";
        auth { type NONE; }
    }
    function sendMessage {
        method POST;
        body { text "${message}"; channel "${channel}"; }
    }
}

// ── Knowledge Base with cross-tenant PUBLIC articles ──
table KnowledgeArticle {
    string title;
    string content;
    string category;
    string status;  // Draft→Review→Published→Retired
    integer version default 1;
    string visibility default "INTERNAL";  // INTERNAL or PUBLIC
    string language default "en";
}

rule AutoPublishKnowledge {
    table KnowledgeArticle;
    trigger AFTER_UPDATE;
    when current.status == "Published";
    then {
        SEND_NOTIFICATION template = "kb_article_published";
        CALL_API createJiraTask;  // Cross-reference in Jira
    }
}
