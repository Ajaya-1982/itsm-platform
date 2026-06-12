package com.itsm.search.domain.model;

import java.util.List;
import java.util.Map;

/**
 * Tenant-scoped search query. The tenant_id is always resolved
 * from TenantContext — never accepted from user input.
 */
public record SearchQuery(
        String query,
        String tableName,
        Map<String, String> filters,
        List<String> facets,
        String sortField,
        String sortDirection,
        int page,
        int size
) {
    public SearchQuery {
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        if (sortDirection == null) sortDirection = "DESC";
    }
}
