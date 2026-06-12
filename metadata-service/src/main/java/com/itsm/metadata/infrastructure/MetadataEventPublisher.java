package com.itsm.metadata.infrastructure;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Publishes metadata lifecycle events to the Spring application context
 * (which can be bridged to Kafka for cross-service consumption).
 */
@Component
public class MetadataEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(MetadataEventPublisher.class);
    private final ApplicationEventPublisher eventPublisher;

    public MetadataEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void tableCreated(SysTable table) {
        publish(new MetadataEvent("TableCreated", table.getName(),
                Map.of("tableId", table.getSysId(), "label", table.getLabel())));
    }

    public void tableAltered(String tableName, Map<String, Object> changes) {
        publish(new MetadataEvent("TableAltered", tableName, changes));
    }

    public void tableDeleted(String tableName) {
        publish(new MetadataEvent("TableDeleted", tableName, Map.of()));
    }

    public void columnAdded(String tableName, SysColumn column) {
        publish(new MetadataEvent("ColumnAdded", tableName,
                Map.of("columnName", column.getName(),
                        "columnType", column.getColumnType().name())));
    }

    public void columnDropped(String tableName, String columnName) {
        publish(new MetadataEvent("ColumnDropped", tableName,
                Map.of("columnName", columnName)));
    }

    private void publish(MetadataEvent event) {
        log.info("Publishing metadata event: type={}, table={}, tenant={}",
                event.type(), event.tableName(), event.tenantId());
        eventPublisher.publishEvent(event);
    }

    /**
     * Lightweight event record carrying all the context consumers need.
     */
    public record MetadataEvent(
            String type,
            String tableName,
            Map<String, Object> details
    ) {
        public String eventId() {
            return UUID.randomUUID().toString();
        }
        public String tenantId() {
            return TenantContext.getOrDefault("default");
        }
        public Instant occurredOn() {
            return Instant.now();
        }
    }
}
