package com.itsm.common.util;

import java.util.regex.Pattern;

/**
 * Lightweight string helpers for the ITSM common kernel.
 * <p>
 * These methods are intentionally kept independent of external libraries
 * so the kernel remains self-contained.
 * </p>
 */
public final class StringUtils {

    private StringUtils() {
        // utility class
    }

    // -------------------------------------------------------------------
    // Sanitize
    // -------------------------------------------------------------------

    private static final Pattern DANGEROUS_CHARS = Pattern.compile("[<>\"'&;]");

    /**
     * Strips characters commonly used in injection attacks ({@code < > " ' & ;})
     * and returns the cleaned string.  Returns {@code null} for {@code null} input.
     */
    public static String sanitize(String input) {
        if (input == null) {
            return null;
        }
        return DANGEROUS_CHARS.matcher(input).replaceAll("");
    }

    // -------------------------------------------------------------------
    // Truncate
    // -------------------------------------------------------------------

    /**
     * Truncates the string to the given length, appending an ellipsis
     * ({@code "..."}) when truncation occurs.  Returns the original string
     * if it is already shorter or equal to {@code maxLength}.
     */
    public static String truncate(String input, int maxLength) {
        if (input == null || maxLength < 0) {
            return input;
        }
        if (maxLength < 3) {
            return input.length() > maxLength
                    ? input.substring(0, maxLength)
                    : input;
        }
        if (input.length() <= maxLength) {
            return input;
        }
        return input.substring(0, maxLength - 3) + "...";
    }

    // -------------------------------------------------------------------
    // Case conversion
    // -------------------------------------------------------------------

    private static final Pattern CAMEL_SPLIT = Pattern.compile("(?<=[a-z])(?=[A-Z])");
    private static final Pattern CAMEL_SPLIT_ALL = Pattern.compile("(?<=[A-Z])(?=[A-Z][a-z])|(?<=[a-z0-9])(?=[A-Z])");
    private static final Pattern SEPARATORS = Pattern.compile("[\\s_\\-]+");

    /**
     * Splits a word at camelCase boundaries into an array of lower-case tokens.
     */
    private static String[] tokenize(String input) {
        // Insert underscores at camel boundaries, then split on all separators
        String withBoundaries = CAMEL_SPLIT_ALL.matcher(input).replaceAll("_");
        return SEPARATORS.split(withBoundaries);
    }

    /**
     * Converts a string to {@code camelCase}.  Input may be separated by
     * spaces, underscores, or hyphens, or be in PascalCase.
     *
     * <pre>{@code
     *   toCamelCase("hello world")   -> "helloWorld"
     *   toCamelCase("HELLO_WORLD")   -> "helloWorld"
     *   toCamelCase("hello-world")   -> "helloWorld"
     *   toCamelCase("HelloWorld")    -> "helloWorld"
     * }</pre>
     */
    public static String toCamelCase(String input) {
        if (isBlank(input)) {
            return input;
        }
        String[] words = tokenize(input);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (word.isEmpty()) {
                continue;
            }
            if (i == 0) {
                sb.append(word.toLowerCase());
            } else {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) {
                    sb.append(word.substring(1).toLowerCase());
                }
            }
        }
        return sb.toString();
    }

    /**
     * Converts a string to {@code snake_case}.
     *
     * <pre>{@code
     *   toSnakeCase("helloWorld")    -> "hello_world"
     *   toSnakeCase("HELLO_WORLD")   -> "hello_world"
     *   toSnakeCase("hello world")   -> "hello_world"
     *   toSnakeCase("Hello-World")   -> "hello_world"
     * }</pre>
     */
    public static String toSnakeCase(String input) {
        if (isBlank(input)) {
            return input;
        }
        // Insert underscores at camel boundaries, replace separators, collapse multiples
        String withUnderscores = CAMEL_SPLIT_ALL.matcher(input).replaceAll("_");
        String normalised = withUnderscores
                .replaceAll("[\\s\\-]+", "_")
                .replaceAll("_+", "_");
        String result = normalised.toLowerCase();
        // Strip leading/trailing underscores
        if (result.startsWith("_")) {
            result = result.substring(1);
        }
        if (result.endsWith("_")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    // -------------------------------------------------------------------
    // Blank checks
    // -------------------------------------------------------------------

    /**
     * {@code true} when the string is {@code null}, empty, or contains only
     * whitespace characters.
     */
    public static boolean isBlank(String input) {
        return input == null || input.isBlank();
    }

    /**
     * {@code true} when the string is not null and contains at least one
     * non-whitespace character.
     */
    public static boolean isNotBlank(String input) {
        return !isBlank(input);
    }
}
