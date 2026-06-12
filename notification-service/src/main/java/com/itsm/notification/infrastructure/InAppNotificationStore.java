package com.itsm.notification.infrastructure;

import com.itsm.notification.domain.model.Notification;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InAppNotificationStore {

    private final EntityManager em;

    public InAppNotificationStore(EntityManager em) {
        this.em = em;
    }

    public List<Notification> getUnread(String userId, String tenantId) {
        return em.createQuery(
                "SELECT n FROM Notification n WHERE n.tenantId = :tenant "
                + "AND n.recipient = :user AND n.channel = 'IN_APP' "
                + "AND n.status = 'SENT' ORDER BY n.sysCreatedOn DESC",
                Notification.class)
                .setParameter("tenant", tenantId)
                .setParameter("user", userId)
                .setMaxResults(20)
                .getResultList();
    }

    public void markRead(String notificationId) {
        Notification n = em.find(Notification.class, notificationId);
        if (n != null) {
            n.setStatus(Notification.READ);
            em.merge(n);
        }
    }
}
