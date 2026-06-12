package com.itsm.common.model;

import java.util.List;

/**
 * Marker interface for aggregate roots in the domain model.
 * <p>
 * An aggregate root is the entry point to a consistency boundary.  It is
 * responsible for collecting domain events that occur during a business
 * operation and exposing them so the application layer can publish them
 * after the transaction commits.
 * </p>
 */
public interface AggregateRoot {

    /**
     * Returns domain events that have been recorded since the last commit
     * (or since the aggregate was constructed).
     *
     * @return unmodifiable or defensive copy of pending events
     */
    List<DomainEvent> getUncommittedEvents();

    /**
     * Clears the internal event buffer.  Callers are expected to invoke this
     * <em>after</em> the pending events have been successfully published.
     */
    void markEventsCommitted();
}
