package com.itsm.common.exception;

import java.util.Map;

/**
 * Thrown when a requested column does not exist in a dynamic table.
 */
public class ColumnNotFoundException extends ItmsException {

    public ColumnNotFoundException(String tableName, String columnName) {
        super("COLUMN_NOT_FOUND",
              "Column '" + columnName + "' not found in table '" + tableName + "'",
              404,
              Map.of("tableName", tableName, "columnName", columnName));
    }
}
