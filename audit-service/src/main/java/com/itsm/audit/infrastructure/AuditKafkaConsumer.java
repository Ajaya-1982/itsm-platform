package com.itsm.audit.infrastructure;

import com.itsm.audit.domain.model.FieldChange;
import com.itsm.audit.domain.service.AuditService;
import com.itsm.common.tenant.TenantContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consumes RecordCreated/Updated/Deleted events from Kafka and
 * translates them into audit entries.
 * <p>
 * The tenant context is restored from the Kafka header before
 * processing so the audit entry is correctly scoped.
 * </p>
 */
@Component
public class AuditKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(AuditKafkaConsumer.class);
    private final AuditService auditService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AuditKafkaConsumer(AuditService auditService) {
        this.auditService = auditService;
    }

    @KafkaListener(topics = "record.created")
    public void onRecordCreated(String payload,
                                 @Header(value = "tenant_id", required = false) String tenantId) {
        try {
            TenantContext.set(tenantId != null ? tenantId : "default");
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(payload, Map.class);
            String tableName = (String) event.get("tableName");
            String recordId = (String) event.get("recordId");
            String changedBy = (String) event.getOrDefault("changedBy", "system");

            Map<String, FieldChange> changes = new HashMap<>();
            @SuppressWarnings("unchecked")
            Map<String, Object> fields = (Map<String, Object>) event.get("fields");
            if (fields != null) {
                fields.forEach((k, v) -> changes.put(k,
                        new FieldChange(k, null, String.valueOf(v),
                                TenantContext.getRequired())));
            }

            auditService.recordAudit(tableName, recordId, "INSERT", changedBy, changes);
            log.debug("Audit recorded for INSERT on {}.{}", tableName, recordId);
        } catch (Exception e) {
            log.error("Failed to process record.created event: {}", e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }

    @KafkaListener(topics = "record.updated")
    public void onRecordUpdated(String payload,
                                 @Header(value = "tenant_id", required = false) String tenantId) {
        try {
            TenantContext.set(tenantId != null ? tenantId : "default");
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(payload, Map.class);
            String tableName = (String) event.get("tableName");
            String recordId = (String) event.get("recordId");
            String changedBy = (String) event.getOrDefault("changedBy", "system");

            Map<String, FieldChange> changes = new HashMap<>();
            @SuppressWarnings("unchecked")
            Map<String, Object> previous = (Map<String, Object>) event.get("previous");
            @SuppressWarnings("unchecked")
            Map<String, Object> current = (Map<String, Object>) event.get("current");

            if (previous != null && current != null) {
                current.forEach((k, newVal) -> {
                    String oldVal = String.valueOf(previous.getOrDefault(k, ""));
                    if (!String.valueOf(newVal).equals(oldVal)) {
                        changes.put(k, new FieldChange(k, oldVal, String.valueOf(newVal),
                                TenantContext.getRequired()));
                    }
                });
            }

            if (!changes.isEmpty()) {
                auditService.recordAudit(tableName, recordId, "UPDATE", changedBy, changes);
            }
            log.debug("Audit recorded for UPDATE on {}.{} ({} fields changed)",
                      tableName, recordId, changes.size());
        } catch (Exception e) {
            log.error("Failed to process record.updated event: {}", e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }

    @KafkaListener(topics = "record.deleted")
    public void onRecordDeleted(String payload,
                                 @Header(value = "tenant_id", required = false) String tenantId) {
        try {
            TenantContext.set(tenantId != null ? tenantId : "default");
            @SuppressWarnings("unchecked")
            Map<String, Object> event = objectMapper.readValue(payload, Map.class);
            String tableName = (String) event.get("tableName");
            String recordId = (String) event.get("recordId");
            String changedBy = (String) event.getOrDefault("changedBy", "system");

            // Delete audit: capture all previous values as oldValue
            @SuppressWarnings("unchecked")
            Map<String, Object> fields = (Map<String, Object>) event.get("fields");
            Map<String, FieldChange> changes = new HashMap<>();
            if (fields != null) {
                fields.forEach((k, v) -> changes.put(k,
                        new FieldChange(k, String.valueOf(v), null,
                                TenantContext.getRequired())));
            }

            auditService.recordAudit(tableName, recordId, "DELETE", changedBy, changes);
            log.debug("Audit recorded for DELETE on {}.{}", tableName, recordId);
        } catch (Exception e) {
            log.error("Failed to process record.deleted event: {}", e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }
}
