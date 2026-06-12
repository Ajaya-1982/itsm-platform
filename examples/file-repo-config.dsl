// =============================================================================
// File Repository Configuration
// =============================================================================

// ── Service Request with file attachments ──
table ServiceRequest extends Task {
    string requestType;
    string justification;

    // File attachment fields
    list<File> supportingDocs;      // Purchase orders, receipts, etc.
    list<File> screenshots;         // Error screenshots for incidents
    File signedContract;            // Single contract document

    // Attachment constraints
    attachments {
        field supportingDocs {
            maxFiles 5;
            maxSizePerFile 10MB;
            allowedTypes ["application/pdf","image/png","image/jpeg",
                          "application/vnd.openxmlformats-officedocument.wordprocessingml.document"];
        }
        field screenshots {
            maxFiles 10;
            maxSizePerFile 5MB;
            allowedTypes ["image/png","image/jpeg","image/gif"];
        }
        field signedContract {
            maxFiles 1;
            maxSizePerFile 25MB;
            allowedTypes ["application/pdf"];
        }
    }
}

// ── Per-tenant storage configuration ──
tenant "acme-corp" {
    file storage {
        backend S3;
        bucket "acme-files-prod";
        region "us-east-1";
        encryption enabled;
        retention {
            active 90 days;
            archiveAfter 365 days;
        }
    }
}

tenant "globex-inc" {
    file storage {
        backend MINIO;
        endpoint "https://minio.globex.internal";
        bucket "globex-files";
        encryption enabled;
        retention {
            active 180 days;  // EU data retention requirements
        }
    }
}

tenant "contoso-ltd" {
    file storage {
        backend MINIO;
        bucket "contoso-files";
        retention {
            active 90 days;
        }
    }
}

// ── Scheduled cleanup job ──
scheduledJob "file-cleanup" {
    schedule "0 0 3 * * ?";
    execution BATCH;
    script """
        fileCleanupService.purgeExpiredFiles();
        fileCleanupService.purgeOrphanedFiles();
    """;
}
