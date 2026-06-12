package com.itsm.common.model;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Convenient base for domain event implementations.
 * <p>
 * Provides an all-args constructor, a fluent builder, and sensible defaults
 * (the event identifier and occurrence instant are set automatically when
 * left empty).  Subclasses only need to fill in the domain-specific fields.
 * </p>
 *
 * <pre>{@code
 *   public class IncidentCreated extends AbstractDomainEvent {
 *       private final String priority;
 *       private final String description;
 *
 *       public IncidentCreated(String aggregateId, String priority, String description) {
 *           super("IncidentCreated", aggregateId, null);
 *           this.priority = priority;
 *           this.description = description;
 *       }
 *   }
 * }</pre>
 */
public abstract class AbstractDomainEvent implements DomainEvent {

    private final String eventId;
    private final String eventType;
    private final String aggregateId;
    private final String tenantId;
    private final Instant occurredOn;
    private final Map<String, Object> metadata;

    /**
     * Full constructor.
     *
     * @param eventType   discriminator (required)
     * @param aggregateId originating aggregate id (required)
     * @param tenantId    tenant that owns this event (nullable for platform events)
     * @param metadata    optional metadata map
     */
    protected AbstractDomainEvent(String eventType,
                                  String aggregateId,
                                  String tenantId,
                                  Map<String, Object> metadata) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = Objects.requireNonNull(eventType, "eventType must not be null");
        this.aggregateId = Objects.requireNonNull(aggregateId, "aggregateId must not be null");
        this.tenantId = tenantId;
        this.occurredOn = Instant.now();
        this.metadata = metadata == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(metadata));
    }

    /**
     * Convenience constructor for events without explicit tenant context
     * (the caller is expected to set the tenant via event metadata or
     * the publishing infrastructure will inject it).
     */
    protected AbstractDomainEvent(String eventType,
                                  String aggregateId,
                                  Map<String, Object> metadata) {
        this(eventType, aggregateId, null, metadata);
    }

    // -----------------------------------------------------------------------
    // DomainEvent contract
    // -----------------------------------------------------------------------

    @Override
    public String eventId() {
        return eventId;
    }

    @Override
    public String eventType() {
        return eventType;
    }

    @Override
    public String aggregateId() {
        return aggregateId;
    }

    @Override
    public String tenantId() {
        return tenantId;
    }

    @Override
    public Instant occurredOn() {
        return occurredOn;
    }

    @Override
    public Map<String, Object> metadata() {
        return metadata;
    }

    // -----------------------------------------------------------------------
    // Object contract
    // -----------------------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AbstractDomainEvent that)) return false;
        return Objects.equals(eventId, that.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(eventId);
    }

    @Override
    public String toString() {
        return "DomainEvent{type=" + eventType
                + ", aggregateId=" + aggregateId
                + ", eventId=" + eventId + "}";
    }

    // -----------------------------------------------------------------------
    // Builder
    // -----------------------------------------------------------------------

    /**
     * Fluent builder for subclasses that want to expose a declarative
     * construction style.
     */
    public abstract static class Builder<B extends Builder<B, E>, E extends AbstractDomainEvent> {

        protected String eventType;
        protected String aggregateId;
        protected Map<String, Object> metadata;

        @SuppressWarnings("unchecked")
        private B self() {
            return (B) this;
        }

        public B eventType(String eventType) {
            this.eventType = eventType;
            return self();
        }

        public B aggregateId(String aggregateId) {
            this.aggregateId = aggregateId;
            return self();
        }

        public B metadata(Map<String, Object> metadata) {
            this.metadata = metadata;
            return self();
        }

        public B metadataEntry(String key, Object value) {
            if (this.metadata == null) {
                this.metadata = new HashMap<>();
            }
            this.metadata.put(key, value);
            return self();
        }

        public abstract E build();
    }
}
