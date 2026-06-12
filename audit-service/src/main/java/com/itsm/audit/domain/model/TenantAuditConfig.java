package com.itsm.audit.domain.model;

import com.itsm.common.model.ValueObject;
import java.util.Objects;

/**
 * Per-tenant audit configuration — retention, export format, purge policy.
 */
public final class TenantAuditConfig implements ValueObject {

    private final int retentionDays;
    private final String exportFormat;  // JSON, CSV, PDF
    private final boolean autoArchive;
    private final String archiveStorage;  // S3, GCS, LOCAL

    public TenantAuditConfig() {
        this(365, "JSON", true, "S3");
    }

    public TenantAuditConfig(int retentionDays, String exportFormat,
                              boolean autoArchive, String archiveStorage) {
        this.retentionDays = retentionDays;
        this.exportFormat = Objects.requireNonNull(exportFormat);
        this.autoArchive = autoArchive;
        this.archiveStorage = Objects.requireNonNull(archiveStorage);
    }

    public int retentionDays() { return retentionDays; }
    public String exportFormat() { return exportFormat; }
    public boolean autoArchive() { return autoArchive; }
    public String archiveStorage() { return archiveStorage; }
}
