package com.itsm.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a component, service, or controller method as tenant-aware.
 * <p>
 * When applied to a controller, the {@code TenantInterceptor} verifies
 * that a valid tenant context is present before the request proceeds.
 * When applied to a service bean, it signals that every method invocation
 * must operate within the current tenant's boundary.
 * </p>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface TenantScoped {
}
