package com.itsm.search.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.common.tenant.TenantContext;
import com.itsm.search.domain.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SearchIndexSynchronizer {

    private static final Logger log = LoggerFactory.getLogger(SearchIndexSynchronizer.class);
    private final SearchService searchService;
    private final ObjectMapper mapper = new ObjectMapper();

    public SearchIndexSynchronizer(SearchService searchService) {
        this.searchService = searchService;
    }

    @KafkaListener(topics = {"record.created", "record.updated"})
    public void onRecordChanged(String payload,
                                 @Header(value = "tenant_id", required = false) String tenantId) {
        try {
            TenantContext.set(tenantId != null ? tenantId : "default");
            @SuppressWarnings("unchecked")
            Map<String, Object> event = mapper.readValue(payload, Map.class);
            String tableName = (String) event.get("tableName");
            String recordId = (String) event.get("recordId");
            @SuppressWarnings("unchecked")
            Map<String, Object> fields = (Map<String, Object>) event.get("fields");

            if (fields != null) {
                searchService.indexRecord(tableName, recordId, fields);
            }
        } catch (Exception e) {
            log.error("Failed to index record: {}", e.getMessage());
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
            Map<String, Object> event = mapper.readValue(payload, Map.class);
            searchService.deleteRecord(
                    (String) event.get("tableName"),
                    (String) event.get("recordId"));
        } catch (Exception e) {
            log.error("Failed to delete record from index: {}", e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }
}
