package com.itsm.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Thin facade over Jackson {@link ObjectMapper} for common serialization
 * operations used across the ITSM platform.
 * <p>
 * The shared {@link #MAPPER} instance is pre-configured with Java 8 time
 * and {@code Optional} support.
 * </p>
 */
public final class JsonUtils {

    private JsonUtils() {
        // utility class
    }

    /**
     * Shared, thread-safe, pre-configured ObjectMapper.
     */
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModules(new JavaTimeModule(), new Jdk8Module());

    // -------------------------------------------------------------------
    // Serialization
    // -------------------------------------------------------------------

    /**
     * Serializes an object to its JSON string representation.
     */
    public static String toJson(Object value) {
        Objects.requireNonNull(value, "value must not be null");
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new UncheckedJsonException("Failed to serialize object to JSON", e);
        }
    }

    // -------------------------------------------------------------------
    // Deserialization
    // -------------------------------------------------------------------

    /**
     * Deserializes a JSON string into an instance of the given class.
     */
    public static <T> T fromJson(String json, Class<T> type) {
        Objects.requireNonNull(json, "json must not be null");
        Objects.requireNonNull(type, "type must not be null");
        try {
            return MAPPER.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new UncheckedJsonException("Failed to deserialize JSON to " + type.getSimpleName(), e);
        }
    }

    /**
     * Deserializes a JSON string using a generic type reference (for
     * parameterised types such as {@code List<User>}).
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        Objects.requireNonNull(json, "json must not be null");
        Objects.requireNonNull(typeReference, "typeReference must not be null");
        try {
            return MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new UncheckedJsonException("Failed to deserialize JSON to " + typeReference.getType(), e);
        }
    }

    // -------------------------------------------------------------------
    // Conversion utilities
    // -------------------------------------------------------------------

    /**
     * Converts an arbitrary object to a {@code Map<String, Object>} by
     * round-tripping through JSON.  The returned map is mutable.
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> toMap(Object value) {
        Objects.requireNonNull(value, "value must not be null");
        return MAPPER.convertValue(value, Map.class);
    }

    /**
     * Evaluates a simple dotted JSON-path expression against a JSON string
     * and returns the leaf value as a string.
     *
     * @param json the raw JSON text
     * @param path dot-separated path (e.g. {@code "address.city"})
     * @return the string value at the path, or {@link Optional#empty()}
     */
    public static Optional<String> jsonPath(String json, String path) {
        Objects.requireNonNull(json, "json must not be null");
        Objects.requireNonNull(path, "path must not be null");
        try {
            JsonNode node = MAPPER.readTree(json);
            String[] segments = path.split("\\.");
            for (String segment : segments) {
                if (node == null) {
                    return Optional.empty();
                }
                node = node.get(segment);
            }
            if (node != null && !node.isNull()) {
                return Optional.of(node.asText());
            }
            return Optional.empty();
        } catch (JsonProcessingException e) {
            throw new UncheckedJsonException("Failed to parse JSON for path extraction", e);
        }
    }

    // -------------------------------------------------------------------
    // Internal exception
    // -------------------------------------------------------------------

    /**
     * Unchecked wrapper for JSON processing errors so callers don't have
     * to deal with checked {@link JsonProcessingException} everywhere.
     */
    public static final class UncheckedJsonException extends RuntimeException {
        public UncheckedJsonException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
