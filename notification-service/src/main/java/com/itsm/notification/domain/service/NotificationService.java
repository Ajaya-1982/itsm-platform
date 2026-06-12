package com.itsm.notification.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.notification.domain.model.*;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final EntityManager em;
    private final TemplateEngine templateEngine;
    private final RecipientResolver recipientResolver;

    public NotificationService(EntityManager em, TemplateEngine templateEngine,
                                RecipientResolver recipientResolver) {
        this.em = em;
        this.templateEngine = templateEngine;
        this.recipientResolver = recipientResolver;
    }

    @Transactional
    public Notification send(String definitionName, String channel,
                              Map<String, Object> recordData,
                              Map<String, String> branding) {
        String tenantId = TenantContext.getRequired();

        NotificationTemplate template = em.createQuery(
                "SELECT t FROM NotificationTemplate t WHERE t.name = :name "
                + "AND t.channel = :channel AND t.tenantId = :tenant",
                NotificationTemplate.class)
                .setParameter("name", definitionName)
                .setParameter("channel", channel)
                .setParameter("tenant", tenantId)
                .getSingleResult();

        NotificationDef def = em.createQuery(
                "SELECT d FROM NotificationDef d WHERE d.name = :name "
                + "AND d.tenantId = :tenant",
                NotificationDef.class)
                .setParameter("name", definitionName)
                .setParameter("tenant", tenantId)
                .getSingleResult();

        String body = templateEngine.process(template, recordData, branding);
        String subject = templateEngine.processSubject(template, recordData);

        List<String> recipients = recipientResolver.resolve(def.getRecipients());
        for (String recipient : recipients) {
            Notification notif = new Notification(recipient, channel, subject, body, tenantId);
            notif.setDefinitionId(def.getSysId());
            notif.setStatus(Notification.SENT);
            notif.setSentAt(Instant.now());

            if (recordData != null) {
                notif.setRelatedTable((String) recordData.get("tableName"));
                notif.setRelatedRecordId((String) recordData.get("sysId"));
            }

            em.persist(notif);
            log.info("Notification sent to '{}' via {}: '{}'", recipient, channel, subject);
        }

        return null; // Return last notification in production
    }

    @Transactional
    public NotificationDef registerDefinition(NotificationDef def) {
        def.setTenantId(TenantContext.getRequired());
        em.persist(def);
        return def;
    }

    public List<Notification> getInbox(String userId) {
        String tenantId = TenantContext.getRequired();
        return em.createQuery(
                "SELECT n FROM Notification n WHERE n.tenantId = :tenant "
                + "AND n.recipient = :user AND n.channel = 'IN_APP' "
                + "ORDER BY n.sysCreatedOn DESC",
                Notification.class)
                .setParameter("tenant", tenantId)
                .setParameter("user", userId)
                .setMaxResults(50)
                .getResultList();
    }
}
