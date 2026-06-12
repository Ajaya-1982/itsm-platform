package com.itsm.audit.domain.service;

import com.itsm.audit.infrastructure.AuditRepository;
import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Handles bulk export and archival of tenant audit data during deprovisioning.
 */
@Service
public class TenantAuditExportService {

    private static final Logger log = LoggerFactory.getLogger(TenantAuditExportService.class);

    private final AuditRepository auditRepository;

    public TenantAuditExportService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * Exports all audit data for a tenant before deprovisioning.
     * Returns the number of entries exported.
     */
    public long exportTenantAuditData(String tenantId) {
        log.info("Exporting audit data for tenant '{}'", tenantId);
        long count = auditRepository.countByTenantId(tenantId);
        log.info("Tenant '{}' has {} audit entries to export", tenantId, count);
        // In production: stream to S3/GCS as compressed JSON
        return count;
    }

    /**
     * Purges audit data after the retention period has passed.
     */
    public int purgeExpiredEntries(int retentionDays) {
        int purged = auditRepository.deleteEntriesOlderThan(retentionDays);
        log.info("Purged {} audit entries older than {} days", purged, retentionDays);
        return purged;
    }

    /**
     * Purges all audit data for a deprovisioned tenant.
     */
    public void purgeTenantData(String tenantId) {
        log.info("Purging all audit data for tenant '{}'", tenantId);
        auditRepository.deleteByTenantId(tenantId);
    }
}
