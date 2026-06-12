package com.itsm.common.tenant;

import java.security.SecureRandom;
import java.util.Locale;

/**
 * Generates unique, human-readable tenant identifiers.
 * <p>
 * Produces 8-character lowercase alphanumeric strings suitable for use
 * in URLs, subdomains, cache keys, and database columns.  No special
 * characters — only {@code [a-z0-9]}.
 * </p>
 */
public final class TenantIdGenerator {

    private static final String CHARS = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    private TenantIdGenerator() {
    }

    /**
     * Generates a random 8-character tenant identifier.
     */
    public static String generate() {
        StringBuilder sb = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }

    /**
     * Validates that a proposed tenant identifier conforms to the format
     * rules: 1–32 characters, lowercase alphanumeric plus hyphens,
     * must start with a letter.
     */
    public static boolean isValid(String candidate) {
        if (candidate == null || candidate.isBlank()) return false;
        if (candidate.length() > 32) return false;
        return candidate.matches("^[a-z][a-z0-9-]{0,31}$");
    }

    /**
     * Normalizes a proposed identifier to canonical form.
     *
     * @throws IllegalArgumentException if the result is invalid
     */
    public static String normalize(String raw) {
        String cleaned = raw.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9-]", "-")
                .replaceAll("-{2,}", "-");
        if (!isValid(cleaned)) {
            throw new IllegalArgumentException(
                    "Invalid tenant identifier: '" + raw + "' → '" + cleaned + "'");
        }
        return cleaned;
    }
}
