package com.itsm.cmdb.domain.model;

import java.util.List;

/**
 * Result of a graph traversal between two CIs.
 */
public record DependencyPath(
        List<String> ciIds,          // Ordered path from source to target
        List<String> relationTypes,  // Relation type for each hop
        int hops,
        long traversalTimeMs
) {
    public static DependencyPath empty() {
        return new DependencyPath(List.of(), List.of(), 0, 0);
    }

    public boolean exists() { return !ciIds.isEmpty(); }
}
