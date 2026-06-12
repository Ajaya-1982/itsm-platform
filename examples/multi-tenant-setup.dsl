// =============================================================================
// Multi-Tenant Configuration Example
// =============================================================================

// ── Tenant: Acme Corporation (US-based, English) ──
tenant "acme-corp" {
    displayName "Acme Corporation";
    locale "en";
    timezone "America/Chicago";

    table Incident extends Task {
        string category;
        choice impact values ("Enterprise","Department","Individual");
        choice urgency values ("Critical","High","Medium","Low");
    }

    table ServiceRequest extends Task {
        choice requestType values ("Hardware","Software","Access","Facilities");
        file supportingDocs maxSize 10MB maxCount 5;
    }

    workflow IncidentManagement {
        state New type INITIAL;
        state InProgress;
        state Resolved;
        state Closed type FINAL;
        transition New -> InProgress on StartWork;
        transition InProgress -> Resolved on Resolve;
        transition Resolved -> Closed on Close;
    }

    rule AutoAssignP1 {
        table Incident;
        trigger BEFORE_INSERT;
        when impact == "Enterprise" && urgency == "Critical";
        then {
            SET_FIELD priority = "1 - Critical";
            SEND_NOTIFICATION template = "p1_incident_notify";
        }
    }

    sla P1Resolution {
        table Incident;
        condition priority == "1 - Critical";
        target 1 hour;
        warning at 75%;
        breach { NOTIFY_GROUP "IT-Managers"; }
    }
}

// ── Tenant: Globex Inc (German, EU data residency) ──
tenant "globex-inc" {
    displayName "Globex Inc GmbH";
    locale "de";
    timezone "Europe/Berlin";

    table Incident extends Task {
        string category;
        choice impact values ("Unternehmen","Abteilung","Einzeln");
    }

    workflow IncidentManagement {
        state Neu type INITIAL;
        state InBearbeitung;
        state Gelöst;
        state Geschlossen type FINAL;
        transition Neu -> InBearbeitung on StartWork;
        transition InBearbeitung -> Gelöst on Resolve;
    }

    ai config {
        provider DeepSeek model "deepseek-chat";
        dataResidency "EU";
        maxTokensPerRequest 2048;
    }
}

// ── Tenant: Contoso Ltd (Japan, Japanese) ──
tenant "contoso-ltd" {
    displayName "Contoso株式会社";
    locale "ja";
    timezone "Asia/Tokyo";

    table Incident extends Task {
        string category;
    }

    notification templates {
        template "incident_created" locale "ja" {
            subject "インシデントが作成されました: ${number}";
            body "優先度: ${priority}\n説明: ${short_description}";
        }
    }

    file storage {
        backend MINIO;
        retentionDays 90;
    }
}
