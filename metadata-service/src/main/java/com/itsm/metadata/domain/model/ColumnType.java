package com.itsm.metadata.domain.model;

/**
 * Represents the data type of a dynamic-table column.
 * <p>
 * The type determines how the column is stored in PostgreSQL, validated,
 * and exposed via the API.  Nested types ({@link #NESTED_OBJECT},
 * {@link #NESTED_ARRAY}) are stored as {@code JSONB}.
 * </p>
 */
public enum ColumnType {

    /** Variable-length character string. Maps to {@code VARCHAR(n)}. */
    STRING,

    /** 32-bit signed integer. Maps to {@code INTEGER}. */
    INTEGER,

    /** 64-bit signed integer. Maps to {@code BIGINT}. */
    LONG,

    /** IEEE 754 double-precision floating-point. Maps to {@code DOUBLE PRECISION}. */
    DOUBLE,

    /** Fixed-point decimal. Maps to {@code DECIMAL(precision, scale)}. */
    DECIMAL,

    /** Boolean true/false. Maps to {@code BOOLEAN}. */
    BOOLEAN,

    /** Date only (no time). Maps to {@code DATE}. */
    DATE,

    /** Date and time with timezone. Maps to {@code TIMESTAMPTZ}. */
    DATETIME,

    /** Foreign-key reference to another dynamic table. Maps to {@code VARCHAR(32)}. */
    REFERENCE,

    /** Single value from a predefined list. Maps to {@code VARCHAR(255)}. */
    CHOICE,

    /** Unstructured JSON. Maps to {@code JSONB}. */
    JSON,

    /** Structured nested object stored as JSONB. Validated against nestedTypeDef. */
    NESTED_OBJECT,

    /** Array of nested objects stored as JSONB. Validated against nestedTypeDef. */
    NESTED_ARRAY,

    /** Encrypted string (AES-256-GCM). Stored as {@code BYTEA} or {@code TEXT}. */
    ENCRYPTED;

    /**
     * Returns {@code true} for types stored as JSONB in PostgreSQL.
     */
    public boolean isNested() {
        return this == NESTED_OBJECT || this == NESTED_ARRAY || this == JSON;
    }

    /**
     * Returns {@code true} for types that can have a length constraint.
     */
    public boolean supportsMaxLength() {
        return this == STRING;
    }

    /**
     * Returns the PostgreSQL column type name for DDL generation.
     */
    public String toSqlType(Integer maxLength) {
        return switch (this) {
            case STRING      -> "VARCHAR(" + (maxLength != null && maxLength > 0 ? maxLength : 255) + ")";
            case INTEGER     -> "INTEGER";
            case LONG        -> "BIGINT";
            case DOUBLE      -> "DOUBLE PRECISION";
            case DECIMAL     -> "DECIMAL(19, 4)";
            case BOOLEAN     -> "BOOLEAN";
            case DATE        -> "DATE";
            case DATETIME    -> "TIMESTAMPTZ";
            case REFERENCE   -> "VARCHAR(32)";
            case CHOICE      -> "VARCHAR(255)";
            case JSON        -> "JSONB";
            case NESTED_OBJECT -> "JSONB";
            case NESTED_ARRAY  -> "JSONB";
            case ENCRYPTED   -> "TEXT";
        };
    }
}
