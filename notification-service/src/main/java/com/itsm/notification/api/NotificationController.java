package com.itsm.notification.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.notification.domain.model.Notification;
import com.itsm.notification.domain.model.NotificationDef;
import com.itsm.notification.domain.model.NotificationTemplate;
import com.itsm.notification.domain.service.NotificationService;
import com.itsm.notification.infrastructure.InAppNotificationStore;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@TenantScoped
public class NotificationController {

    private final NotificationService notificationService;
    private final InAppNotificationStore inboxStore;
    private final EntityManager em;

    public NotificationController(NotificationService notificationService,
                                   InAppNotificationStore inboxStore,
                                   EntityManager em) {
        this.notificationService = notificationService;
        this.inboxStore = inboxStore;
        this.em = em;
    }

    @PostMapping("/definitions")
    public ResponseEntity<NotificationDef> createDefinition(
            @RequestBody NotificationDef def) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.registerDefinition(def));
    }

    @GetMapping("/definitions")
    public ResponseEntity<List<NotificationDef>> listDefinitions() {
        String tenantId = TenantContext.getRequired();
        return ResponseEntity.ok(em.createQuery(
                "SELECT d FROM NotificationDef d WHERE d.tenantId = :tenant",
                NotificationDef.class)
                .setParameter("tenant", tenantId)
                .getResultList());
    }

    @PostMapping("/templates")
    public ResponseEntity<NotificationTemplate> createTemplate(
            @RequestBody NotificationTemplate template) {
        template.setTenantId(TenantContext.getRequired());
        em.persist(template);
        return ResponseEntity.status(HttpStatus.CREATED).body(template);
    }

    @GetMapping("/inbox/{userId}")
    public ResponseEntity<List<Notification>> getInbox(@PathVariable String userId) {
        return ResponseEntity.ok(notificationService.getInbox(userId));
    }

    @PostMapping("/inbox/{notificationId}/read")
    public ResponseEntity<?> markRead(@PathVariable String notificationId) {
        inboxStore.markRead(notificationId);
        return ResponseEntity.ok(Map.of("status", "READ"));
    }

    @PostMapping("/send")
    public ResponseEntity<?> send(@RequestBody Map<String, Object> request) {
        String definitionName = (String) request.get("definitionName");
        String channel = (String) request.get("channel");
        @SuppressWarnings("unchecked")
        Map<String, Object> recordData = (Map<String, Object>) request.get("recordData");
        @SuppressWarnings("unchecked")
        Map<String, String> branding = (Map<String, String>) request.get("branding");

        notificationService.send(definitionName, channel, recordData, branding);
        return ResponseEntity.ok(Map.of("status", "SENT"));
    }
}
