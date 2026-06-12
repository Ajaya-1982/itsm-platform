package com.itsm.notification.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.common.tenant.TenantContext;
import com.itsm.notification.domain.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationKafkaConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationKafkaConsumer.class);
    private final NotificationService notificationService;
    private final ObjectMapper mapper = new ObjectMapper();

    public NotificationKafkaConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "notification.requests")
    public void onNotificationRequest(String payload,
                                       @Header(value = "tenant_id", required = false) String tenantId) {
        try {
            TenantContext.set(tenantId != null ? tenantId : "default");
            @SuppressWarnings("unchecked")
            Map<String, Object> event = mapper.readValue(payload, Map.class);

            String definitionName = (String) event.get("definitionName");
            String channel = (String) event.get("channel");
            @SuppressWarnings("unchecked")
            Map<String, Object> recordData = (Map<String, Object>) event.get("recordData");
            @SuppressWarnings("unchecked")
            Map<String, String> branding = (Map<String, String>) event.get("branding");

            notificationService.send(definitionName, channel, recordData, branding);
            log.debug("Notification request processed: definition='{}', channel='{}'",
                      definitionName, channel);
        } catch (Exception e) {
            log.error("Failed to process notification request: {}", e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }
}
