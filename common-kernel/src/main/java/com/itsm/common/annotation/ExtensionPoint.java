package com.itsm.common.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks an interface (or abstract class) as a pluggable extension point.
 * <p>
 * Plugins implement extension points to contribute behaviour to the core
 * platform without coupling the core to any specific implementation.
 * </p>
 *
 * <pre>{@code
 *   @ExtensionPoint(name = "notification-provider", description = "Sends notifications")
 *   public interface NotificationProvider {
 *       void send(Notification notification);
 *   }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ExtensionPoint {

    /**
     * Canonical name of the extension point (used for plugin wiring).
     */
    String name();

    /**
     * Human-readable description of the capability this extension provides.
     */
    String description() default "";
}
