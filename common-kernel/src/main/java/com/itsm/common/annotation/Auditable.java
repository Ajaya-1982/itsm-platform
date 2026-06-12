package com.itsm.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method whose invocation should be recorded in the audit log.
 * <p>
 * Typically used on service-layer methods that represent a business-meaningful
 * action (create, update, delete, approve, etc.).  An AOP aspect intercepts
 * methods annotated with {@code @Auditable} and persists an audit entry.
 * </p>
 *
 * <pre>{@code
 *   @Auditable(action = "incident-resolved", description = "Incident was resolved")
 *   public void resolveIncident(String incidentId) { ... }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Auditable {

    /**
     * Short action code (e.g. {@code "incident-created"}).  If left empty
     * the framework may derive it from the method name.
     */
    String action() default "";

    /**
     * Human-readable description of the audited action.
     */
    String description() default "";
}
