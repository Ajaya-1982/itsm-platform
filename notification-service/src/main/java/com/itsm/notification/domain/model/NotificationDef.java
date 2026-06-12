package com.itsm.notification.domain.model;

import com.itsm.common.model.TenantAwareEntity;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "notification_def")
public class NotificationDef extends TenantAwareEntity {

    @Column(name = "name", length = 128, nullable = false)
    private String name;

    @Column(name = "channels", length = 100, nullable = false)
    private String channels;  // Comma-separated: EMAIL,SMS,IN_APP,WEBHOOK

    @Column(name = "template", columnDefinition = "TEXT")
    private String template;

    @Column(name = "condition_expression", columnDefinition = "TEXT")
    private String conditionExpression;

    @Column(name = "recipients", columnDefinition = "jsonb")
    private String recipients;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public static final String EMAIL = "EMAIL";
    public static final String SMS = "SMS";
    public static final String IN_APP = "IN_APP";
    public static final String WEBHOOK = "WEBHOOK";

    protected NotificationDef() {}

    public NotificationDef(String name, String channels, String tenantId) {
        super(tenantId);
        this.name = Objects.requireNonNull(name);
        this.channels = Objects.requireNonNull(channels);
    }

    public String getName() { return name; }
    public void setName(String n) { this.name = n; }
    public String getChannels() { return channels; }
    public void setChannels(String c) { this.channels = c; }
    public String getTemplate() { return template; }
    public void setTemplate(String t) { this.template = t; }
    public String getConditionExpression() { return conditionExpression; }
    public void setConditionExpression(String c) { this.conditionExpression = c; }
    public String getRecipients() { return recipients; }
    public void setRecipients(String r) { this.recipients = r; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean a) { this.isActive = a; }
}
