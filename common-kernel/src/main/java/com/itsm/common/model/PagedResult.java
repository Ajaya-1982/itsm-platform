package com.itsm.common.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable page of results suitable for paginated API responses.
 * <p>
 * Uses Java 21 record semantics so equality, hashing, and toString are
 * derived automatically from the component fields.
 * </p>
 *
 * <pre>{@code
 *   PagedResult<Ticket> page = PagedResult.of(tickets, total, 0, 20);
 *   if (page.isLast()) { ... }
 * }</pre>
 *
 * @param <T>          the type of elements in the page
 * @param content      the list of items for the current page (never null)
 * @param totalElements total number of elements across all pages
 * @param totalPages   calculated or known number of pages
 * @param pageNumber   zero-based page index
 * @param pageSize     maximum number of items per page
 */
public record PagedResult<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int pageNumber,
        int pageSize) {

    public PagedResult {
        Objects.requireNonNull(content, "content must not be null");
        content = Collections.unmodifiableList(content);
        if (pageNumber < 0) {
            throw new IllegalArgumentException("pageNumber must be >= 0");
        }
        if (pageSize < 1) {
            throw new IllegalArgumentException("pageSize must be >= 1");
        }
        if (totalPages < 0) {
            throw new IllegalArgumentException("totalPages must be >= 0");
        }
    }

    /**
     * Convenience factory: computes {@code totalPages} from {@code totalElements}
     * and {@code pageSize}, then calls the canonical constructor.
     */
    public static <T> PagedResult<T> of(List<T> content,
                                        long totalElements,
                                        int pageNumber,
                                        int pageSize) {
        int computedPages = (int) Math.ceil((double) totalElements / Math.max(pageSize, 1));
        return new PagedResult<>(content, totalElements, computedPages, pageNumber, pageSize);
    }

    /**
     * Factory for an empty page (no content, zero total elements).
     */
    public static <T> PagedResult<T> empty(int pageNumber, int pageSize) {
        return new PagedResult<>(Collections.emptyList(), 0, 0, pageNumber, pageSize);
    }

    /**
     * {@code true} when there is no content on this page.
     */
    public boolean isEmpty() {
        return content.isEmpty();
    }

    /**
     * {@code true} when this is the last available page.
     */
    public boolean isLast() {
        return pageNumber >= totalPages - 1 || isEmpty();
    }
}
