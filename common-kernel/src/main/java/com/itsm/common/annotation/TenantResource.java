package com.itsm.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a resource — cache region, search index, Kafka topic, or storage
 * path — that must be namespaced by tenant identifier.
 * <p>
 * Infrastructure components use this annotation to automatically prefix
 * resource identifiers with {@code {tenantId}:} so that data from
 * different tenants never co-mingles in shared infrastructure.
 * </p>
 *
 * <pre>{@code
 *   @TenantResource
 *   public class MetadataCache {
 *       // cache keys become "acme-corp:metadata:table:incident"
 *   }
 * }</pre>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface TenantResource {
}
