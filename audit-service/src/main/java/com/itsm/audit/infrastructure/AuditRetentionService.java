package com.itsm.audit.infrastructure;

import com.itsm.audit.domain.service.TenantAuditExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled job that enforces audit retention policies.
 * <p>
 * Runs daily to purge entries past their retention period.
 * Retention is configurable per tenant via TenantConfig.retentionDays.
 * </p>
 */
@Component
public class AuditRetentionService {

    private static final Logger log = LoggerFactory.getLogger(AuditRetentionService.class);
    private final TenantAuditExportService exportService;

    public AuditRetentionService(TenantAuditExportService exportService) {
        this.exportService = exportService;
    }

    @Scheduled(cron = "0 0 3 * * ?")  // Daily at 3 AM
    public void enforceRetentionPolicies() {
        log.info("Starting audit retention enforcement...");
        int defaultRetentionDays = 365;
        int purged = exportService.purgeExpiredEntries(defaultRetentionDays);
        log.info("Audit retention complete: {} entries purged", purged);
    }
}
