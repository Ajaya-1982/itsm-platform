package com.itsm.common.exception;

import java.util.Map;

/**
 * Thrown when an operation is denied due to insufficient permissions
 * (HTTP 403 Forbidden).
 */
public class SecurityException extends ItmsException {

    private static final String ERROR_CODE = "SECURITY_ERROR";
    private static final int HTTP_STATUS = 403;

    public SecurityException(String message) {
        super(ERROR_CODE, message, HTTP_STATUS, Map.of());
    }

    public SecurityException(String message, Map<String, Object> details) {
        super(ERROR_CODE, message, HTTP_STATUS, details);
    }
}
