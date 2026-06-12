package com.itsm.common.exception;

import java.util.Map;

/**
 * Thrown when a specific record cannot be found in a given table.
 */
public class RecordNotFoundException extends ItmsException {

    private static final String ERROR_CODE = "RECORD_NOT_FOUND";
    private static final int HTTP_STATUS = 404;

    /**
     * @param tableName the table that was searched
     * @param recordId  the identifier of the missing record
     */
    public RecordNotFoundException(String tableName, String recordId) {
        super(ERROR_CODE,
                "Record not found in table '" + tableName + "': " + recordId,
                HTTP_STATUS,
                Map.of("tableName", tableName, "recordId", recordId));
    }
}
