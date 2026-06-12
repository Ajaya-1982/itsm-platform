package com.itsm.common.util;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Stateless date/time helpers for the ITSM common kernel.
 * <p>
 * All methods operate on {@link Instant} (UTC) by default.  Methods that
 * involve business-hours calculations use {@link #DEFAULT_ZONE} as the
 * time-zone reference.
 * </p>
 */
public final class DateUtils {

    /** Default time-zone for business-hour calculations. */
    public static final ZoneId DEFAULT_ZONE = ZoneId.of("UTC");

    private DateUtils() {
        // utility class — prevent instantiation
    }

    // -------------------------------------------------------------------
    // Current time
    // -------------------------------------------------------------------

    /**
     * Shorthand for {@link Instant#now()}.
     */
    public static Instant now() {
        return Instant.now();
    }

    // -------------------------------------------------------------------
    // Format / parse
    // -------------------------------------------------------------------

    /**
     * Formats an instant using the supplied formatter.
     */
    public static String format(Instant instant, DateTimeFormatter formatter) {
        Objects.requireNonNull(instant, "instant must not be null");
        Objects.requireNonNull(formatter, "formatter must not be null");
        return formatter.format(instant.atZone(DEFAULT_ZONE));
    }

    /**
     * Parses a date/time string into an {@link Instant}.
     */
    public static Instant parse(String text, DateTimeFormatter formatter) {
        Objects.requireNonNull(text, "text must not be null");
        Objects.requireNonNull(formatter, "formatter must not be null");
        return Instant.from(formatter.parse(text));
    }

    // -------------------------------------------------------------------
    // Duration calculations
    // -------------------------------------------------------------------

    /**
     * Returns the absolute number of whole days between two instants.
     */
    public static long daysBetween(Instant start, Instant end) {
        Objects.requireNonNull(start, "start must not be null");
        Objects.requireNonNull(end, "end must not be null");
        return Math.abs(ChronoUnit.DAYS.between(start, end));
    }

    // -------------------------------------------------------------------
    // Business hours
    // -------------------------------------------------------------------

    /**
     * Checks whether the given instant falls within standard business hours
     * (Monday–Friday, 09:00–17:00 inclusive) in the {@link #DEFAULT_ZONE}.
     */
    public static boolean isBusinessHours(Instant instant) {
        return isBusinessHours(instant, DEFAULT_ZONE);
    }

    /**
     * Checks whether the given instant falls within standard business hours
     * in the specified time-zone.
     */
    public static boolean isBusinessHours(Instant instant, ZoneId zone) {
        Objects.requireNonNull(instant, "instant must not be null");
        Objects.requireNonNull(zone, "zone must not be null");

        ZonedDateTime zdt = instant.atZone(zone);
        DayOfWeek day = zdt.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return false;
        }
        int hour = zdt.getHour();
        return hour >= 9 && hour < 17;
    }

    /**
     * Adds the specified number of business days (skipping weekends) to an
     * instant, preserving the time-of-day.
     */
    public static Instant addBusinessDays(Instant instant, int businessDays) {
        Objects.requireNonNull(instant, "instant must not be null");

        int remaining = Math.abs(businessDays);
        int direction = businessDays < 0 ? -1 : 1;

        ZonedDateTime zdt = instant.atZone(DEFAULT_ZONE);
        while (remaining > 0) {
            zdt = zdt.plusDays(direction);
            DayOfWeek day = zdt.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                remaining--;
            }
        }
        return zdt.toInstant();
    }
}
