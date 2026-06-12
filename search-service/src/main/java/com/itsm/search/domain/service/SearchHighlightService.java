package com.itsm.search.domain.service;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Generates search hit highlights with context snippets.
 * <p>
 * Extracts fragments around matching terms and wraps them in
 * {@code <em>} tags for display in search results.
 * </p>
 */
@Component
public class SearchHighlightService {

    private static final int FRAGMENT_SIZE = 150;
    private static final int MAX_FRAGMENTS = 3;

    /**
     * Highlights matching terms in field values across search results.
     *
     * @param records the search result records
     * @param query   the original search query (space-separated terms)
     * @param fields  which fields to generate highlights for
     * @return recordId → (fieldName → list of highlighted fragments)
     */
    public Map<String, Map<String, List<String>>> generateHighlights(
            List<Map<String, Object>> records,
            String query,
            Set<String> fields) {

        if (query == null || query.isBlank() || records.isEmpty()) {
            return Collections.emptyMap();
        }

        String[] terms = query.toLowerCase(Locale.ROOT).split("\\s+");
        Map<String, Map<String, List<String>>> highlights = new LinkedHashMap<>();

        for (Map<String, Object> record : records) {
            String recordId = String.valueOf(record.getOrDefault("sysId", ""));
            Map<String, List<String>> fieldHighlights = new LinkedHashMap<>();

            for (String field : fields) {
                Object value = record.get(field);
                if (value == null) continue;

                String text = String.valueOf(value);
                List<String> fragments = extractFragments(text, terms);
                if (!fragments.isEmpty()) {
                    fieldHighlights.put(field, fragments);
                }
            }

            if (!fieldHighlights.isEmpty()) {
                highlights.put(recordId, fieldHighlights);
            }
        }

        return highlights;
    }

    private List<String> extractFragments(String text, String[] terms) {
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> fragments = new ArrayList<>();

        for (String term : terms) {
            int idx = lower.indexOf(term);
            while (idx >= 0 && fragments.size() < MAX_FRAGMENTS) {
                int start = Math.max(0, idx - FRAGMENT_SIZE / 2);
                int end = Math.min(text.length(), idx + term.length() + FRAGMENT_SIZE / 2);

                String fragment = text.substring(start, end);
                // Highlight the matching term
                fragment = fragment.replaceAll(
                        "(?i)" + Pattern.quote(term),
                        "<em>" + term.toUpperCase() + "</em>");

                if (start > 0) fragment = "…" + fragment;
                if (end < text.length()) fragment = fragment + "…";

                fragments.add(fragment);
                idx = lower.indexOf(term, idx + term.length());
            }
        }

        return fragments;
    }
}
