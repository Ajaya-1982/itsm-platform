package com.itsm.filerepo.infrastructure;

import com.itsm.common.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FileEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(FileEventPublisher.class);
    private final ApplicationEventPublisher publisher;

    public FileEventPublisher(ApplicationEventPublisher publisher) { this.publisher = publisher; }

    public void fileUploaded(String fileId, String fileName, String tenantId) {
        publish("file.uploaded", Map.of("fileId", fileId, "fileName", fileName,
                "tenantId", tenantId));
    }

    public void fileDownloaded(String fileId, String tenantId) {
        publish("file.downloaded", Map.of("fileId", fileId, "tenantId", tenantId));
    }

    public void fileDeleted(String fileId, String tenantId) {
        publish("file.deleted", Map.of("fileId", fileId, "tenantId", tenantId));
    }

    public void fileAttached(String fileId, String tableName, String recordId,
                              String tenantId) {
        publish("file.attached", Map.of("fileId", fileId, "tableName", tableName,
                "recordId", recordId, "tenantId", tenantId));
    }

    private void publish(String type, Map<String, String> payload) {
        log.debug("Publishing event: type={}, tenant={}", type,
                payload.get("tenantId"));
        publisher.publishEvent(new FileEvent(type, payload));
    }

    public record FileEvent(String type, Map<String, String> payload) {}
}
