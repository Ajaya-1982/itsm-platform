package com.itsm.common.model;

import java.util.Objects;

/**
 * Specification pattern — encapsulates a business rule that can be combined
 * with other rules using boolean logic.
 * <p>
 * Inspired by Evans &amp; Fowler.  Typical usage:
 * </p>
 *
 * <pre>{@code
 *   Specification<Ticket> urgent = new UrgentTicketSpec();
 *   Specification<Ticket> assigned = new AssignedTicketSpec();
 *   Specification<Ticket> urgentAndAssigned = urgent.and(assigned);
 *
 *   if (urgentAndAssigned.isSatisfiedBy(ticket)) { ... }
 * }</pre>
 *
 * @param <T> the domain object type being checked
 */
@FunctionalInterface
public interface Specification<T> {

    /**
     * Evaluates whether the candidate satisfies this specification.
     */
    boolean isSatisfiedBy(T candidate);

    /**
     * Combines this specification with another using logical AND.
     */
    default Specification<T> and(Specification<T> other) {
        Objects.requireNonNull(other, "other specification must not be null");
        return candidate -> this.isSatisfiedBy(candidate) && other.isSatisfiedBy(candidate);
    }

    /**
     * Combines this specification with another using logical OR.
     */
    default Specification<T> or(Specification<T> other) {
        Objects.requireNonNull(other, "other specification must not be null");
        return candidate -> this.isSatisfiedBy(candidate) || other.isSatisfiedBy(candidate);
    }

    /**
     * Returns the logical negation of this specification.
     */
    default Specification<T> not() {
        return candidate -> !this.isSatisfiedBy(candidate);
    }

    /**
     * A specification that is always satisfied (tautology).
     */
    static <T> Specification<T> alwaysTrue() {
        return candidate -> true;
    }
}
