package com.itsm.filerepo.domain.model;

import java.time.Instant;
import java.util.List;

public record FileQuery(
        String tenantId,
        String tableName,
        List<String> mimeTypes,
        String uploadedBy,
        Instant fromDate,
        Instant toDate,
        String searchText,
        String sortField,
        String sortDirection,
        int page,
        int size
) {
    public FileQuery {
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        if (sortDirection == null) sortDirection = "DESC";
        if (sortField == null || sortField.isBlank()) sortField = "uploadedOn";
    }
}
