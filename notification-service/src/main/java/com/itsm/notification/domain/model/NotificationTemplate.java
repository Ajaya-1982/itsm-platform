package com.itsm.notification.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "notification_template")
public class NotificationTemplate extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "locale", length = 10, nullable = false)
    private String locale;

    @Column(name = "subject_template", columnDefinition = "TEXT")
    private String subjectTemplate;

    @Column(name = "body_template", columnDefinition = "TEXT", nullable = false)
    private String bodyTemplate;

    @Column(name = "channel", length = 20, nullable = false)
    private String channel;

    protected NotificationTemplate() {}

    public NotificationTemplate(String name, String locale, String bodyTemplate,
                                 String channel, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.locale = Objects.requireNonNull(locale);
        this.bodyTemplate = Objects.requireNonNull(bodyTemplate);
        this.channel = Objects.requireNonNull(channel);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getLocale() { return locale; }
    public void setLocale(String l) { this.locale = l; }
    public String getSubjectTemplate() { return subjectTemplate; }
    public void setSubjectTemplate(String s) { this.subjectTemplate = s; }
    public String getBodyTemplate() { return bodyTemplate; }
    public void setBodyTemplate(String b) { this.bodyTemplate = b; }
    public String getChannel() { return channel; }
    public void setChannel(String c) { this.channel = c; }
}
