package com.itsm.common.model;

import java.time.Instant;
import java.util.Map;

/**
 * Contract for a domain event emitted by an aggregate root.
 * <p>
 * Every event carries a unique identifier, a type discriminator, a reference
 * to the originating aggregate, the instant it occurred, and an open-ended
 * metadata map for extension points such as correlation identifiers, tenant
 * context, or causation chains.
 * </p>
 */
public interface DomainEvent {

    /**
     * Universally-unique identifier for this event instance.
     */
    String eventId();

    /**
     * Discriminator that describes the kind of event (e.g. {@code "IncidentCreated"}).
     */
    String eventType();

    /**
     * Identifier of the aggregate that produced this event.
     */
    String aggregateId();

    /**
     * Instant when the event was recorded.
     */
    Instant occurredOn();

    /**
     * Identifier of the tenant that owns this event.
     * {@code null} for platform-level events (e.g. tenant provisioning).
     */
    String tenantId();

    /**
     * Additional contextual data serialisable as key-value pairs.
     */
    Map<String, Object> metadata();
}
