package com.itsm.common.exception;

import java.util.Map;

/**
 * Thrown when an integration call (REST, gRPC, SOAP, webhook) fails.
 */
public class IntegrationException extends ItmsException {

    public IntegrationException(String message) {
        super("INTEGRATION_ERROR", message, 502);
    }

    public IntegrationException(String message, Throwable cause) {
        super("INTEGRATION_ERROR", message, 502, Map.of("cause", cause.getMessage()));
        initCause(cause);
    }
}
