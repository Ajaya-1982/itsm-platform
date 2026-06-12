package com.itsm.common.exception;

import java.util.Map;

/**
 * Thrown when a dynamic table referenced by name cannot be located.
 */
public class TableNotFoundException extends ItmsException {

    private static final String ERROR_CODE = "TABLE_NOT_FOUND";
    private static final int HTTP_STATUS = 404;

    /**
     * @param tableName the name of the table that was not found
     */
    public TableNotFoundException(String tableName) {
        super(ERROR_CODE,
                "Table not found: " + tableName,
                HTTP_STATUS,
                Map.of("tableName", tableName));
    }
}
