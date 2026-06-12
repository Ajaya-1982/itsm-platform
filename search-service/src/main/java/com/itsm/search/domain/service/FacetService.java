package com.itsm.search.domain.service;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class FacetService {

    /**
     * Computes facet counts from search results.
     * Returns a map of facet field → (value → count).
     */
    public Map<String, Map<String, Long>> computeFacets(
            List<Map<String, Object>> records, List<String> facetFields) {
        if (records.isEmpty() || facetFields == null || facetFields.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Map<String, Long>> facets = new LinkedHashMap<>();
        for (String field : facetFields) {
            Map<String, Long> counts = new LinkedHashMap<>();
            for (Map<String, Object> record : records) {
                Object value = record.get(field);
                if (value != null) {
                    counts.merge(String.valueOf(value), 1L, Long::sum);
                }
            }
            facets.put(field, counts);
        }
        return facets;
    }
}
