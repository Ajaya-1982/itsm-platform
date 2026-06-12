package com.itsm.search.domain.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public record SearchResult(
        List<Map<String, Object>> records,
        Map<String, Map<String, Long>> facets,
        long totalHits,
        Map<String, List<String>> highlights,
        int page,
        int size,
        long tookMs
) {
    public static SearchResult empty(int page, int size) {
        return new SearchResult(Collections.emptyList(), Collections.emptyMap(),
                0, Collections.emptyMap(), page, size, 0);
    }
}
