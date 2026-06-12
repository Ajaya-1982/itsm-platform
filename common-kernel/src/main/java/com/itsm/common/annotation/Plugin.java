package com.itsm.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class as an ITSM platform plugin.
 * <p>
 * Plugins are discovered at startup via classpath scanning and registered
 * in the plugin registry.  Each plugin declares a unique name, a version
 * string, and an optional human-readable description.
 * </p>
 *
 * <pre>{@code
 *   @Plugin(name = "notify-email", version = "2.0.0", description = "Email notifications")
 *   public class EmailNotificationPlugin implements NotificationProvider { ... }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Plugin {

    /**
     * Unique name for the plugin (used as the registration key).
     */
    String name();

    /**
     * Semantic version string (defaults to {@code "1.0.0"}).
     */
    String version() default "1.0.0";

    /**
     * Human-readable summary of what the plugin does.
     */
    String description() default "";
}
