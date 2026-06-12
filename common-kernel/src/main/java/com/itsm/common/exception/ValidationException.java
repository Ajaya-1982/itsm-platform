package com.itsm.common.exception;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Thrown when input validation fails, carrying a list of per-field or
 * global error descriptions.
 */
public class ValidationException extends ItmsException {

    private static final String ERROR_CODE = "VALIDATION_FAILED";
    private static final int HTTP_STATUS = 400;

    private final List<String> errors;

    /**
     * @param message a summary message and single error description
     */
    public ValidationException(String message) {
        this(message, List.of(message));
    }

    /**
     * @param message a summary message
     * @param errors  the list of individual validation errors (may be empty)
     */
    public ValidationException(String message, List<String> errors) {
        super(ERROR_CODE, message, HTTP_STATUS,
                Map.of("errors", errors == null ? Collections.emptyList() : List.copyOf(errors)));
        this.errors = errors == null
                ? Collections.emptyList()
                : List.copyOf(errors);
    }

    /**
     * Returns the immutable list of individual validation error descriptions.
     */
    public List<String> getErrors() {
        return errors;
    }
}
