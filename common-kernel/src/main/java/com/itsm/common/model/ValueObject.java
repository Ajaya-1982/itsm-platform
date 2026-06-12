package com.itsm.common.model;

/**
 * Marker interface for value objects in the domain model.
 * <p>
 * A value object has no conceptual identity; it is defined entirely by its
 * attributes.  Two value objects are considered equal when all of their
 * fields are equal.  Implementations are expected to be immutable and to
 * honour the equals/hashCode contract accordingly.
 * </p>
 */
public interface ValueObject {
    // Marker interface — no methods required.
}
