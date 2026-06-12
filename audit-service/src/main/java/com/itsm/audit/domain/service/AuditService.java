package com.itsm.audit.domain.service;

import com.itsm.audit.domain.model.AuditEntry;
import com.itsm.audit.domain.model.AuditQuery;
import com.itsm.audit.domain.model.FieldChange;
import com.itsm.audit.infrastructure.AuditRepository;
import com.itsm.common.model.PagedResult;
import com.itsm.common.tenant.TenantContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private final AuditRepository auditRepository;
    private final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Transactional
    public AuditEntry recordAudit(String tableName, String recordId, String operation,
                                   String changedBy, Map<String, FieldChange> changes) {
        String tenantId = TenantContext.getRequired();
        AuditEntry entry = new AuditEntry(tableName, recordId, operation, changedBy, tenantId);
        for (Map.Entry<String, FieldChange> fc : changes.entrySet()) {
            entry.addFieldChange(new FieldChange(fc.getKey(),
                    fc.getValue().getOldValue(), fc.getValue().getNewValue(), tenantId));
        }
        AuditEntry saved = auditRepository.save(entry);
        log.debug("Audit recorded: {} on {}.{} by {} ({} changes)",
                  operation, tableName, recordId, changedBy, changes.size());
        return saved;
    }

    public List<AuditEntry> getTrail(String tableName, String recordId) {
        return auditRepository.findByTableNameAndRecordIdAndTenantIdOrderByChangedOnDesc(
                tableName, recordId, TenantContext.getRequired());
    }

    public PagedResult<AuditEntry> queryAudits(AuditQuery query) {
        return auditRepository.query(query, TenantContext.getRequired());
    }

    public List<FieldChange> getChangesByField(String tableName, String fieldName) {
        return auditRepository.findFieldChangesByTableAndField(
                tableName, fieldName, TenantContext.getRequired());
    }

    public PagedResult<AuditEntry> getChangesByUser(String changedBy, int page, int size) {
        return auditRepository.findByChangedBy(changedBy,
                TenantContext.getRequired(), page, size);
    }

    public byte[] export(AuditQuery query, String format) {
        List<AuditEntry> entries = auditRepository.query(query,
                TenantContext.getRequired()).content();
        try {
            if ("CSV".equalsIgnoreCase(format)) {
                return toCsv(entries);
            }
            return mapper.writeValueAsBytes(entries);
        } catch (Exception e) {
            log.error("Export failed: {}", e.getMessage());
            return "[]".getBytes();
        }
    }

    private byte[] toCsv(List<AuditEntry> entries) {
        StringBuilder sb = new StringBuilder();
        sb.append("auditId,tableName,recordId,operation,changedBy,changedOn,fieldName,oldValue,newValue\n");
        for (AuditEntry e : entries) {
            for (FieldChange fc : e.getFieldChanges()) {
                sb.append(e.getSysId()).append(",")
                  .append(escapeCsv(e.getTableName())).append(",")
                  .append(escapeCsv(e.getRecordId())).append(",")
                  .append(e.getOperation()).append(",")
                  .append(escapeCsv(e.getChangedBy())).append(",")
                  .append(e.getChangedOn()).append(",")
                  .append(escapeCsv(fc.getFieldName())).append(",")
                  .append(escapeCsv(fc.getOldValue())).append(",")
                  .append(escapeCsv(fc.getNewValue())).append("\n");
            }
            if (e.getFieldChanges().isEmpty()) {
                sb.append(e.getSysId()).append(",")
                  .append(escapeCsv(e.getTableName())).append(",")
                  .append(escapeCsv(e.getRecordId())).append(",")
                  .append(e.getOperation()).append(",")
                  .append(escapeCsv(e.getChangedBy())).append(",")
                  .append(e.getChangedOn()).append(",,,\n");
            }
        }
        return sb.toString().getBytes();
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
