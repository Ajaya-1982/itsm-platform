package com.itsm.common.exception;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Abstract base for all checked-style runtime exceptions in the ITSM module.
 * <p>
 * Every subclass carries an error code, an HTTP status hint, and an
 * extensible details map so that global exception handlers can produce
 * consistent error responses.
 * </p>
 */
public abstract class ItmsException extends RuntimeException {

    /**
     * Stable error code suitable for API consumers (e.g. {@code "RECORD_NOT_FOUND"}).
     */
    private final String errorCode;

    /**
     * HTTP status code hint for REST responses.
     */
    private final int httpStatus;

    /**
     * Additional structured details about the error.
     */
    private final Map<String, Object> details;

    protected ItmsException(String errorCode, String message) {
        this(errorCode, message, 500, Collections.emptyMap());
    }

    protected ItmsException(String errorCode, String message, int httpStatus) {
        this(errorCode, message, httpStatus, Collections.emptyMap());
    }

    protected ItmsException(String errorCode,
                            String message,
                            int httpStatus,
                            Map<String, Object> details) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
        this.details = details == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(details));
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public String getErrorCode() {
        return errorCode;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public Map<String, Object> getDetails() {
        return details;
    }
}
