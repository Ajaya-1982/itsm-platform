package com.itsm.scheduler.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages partition-to-node assignment using consistent hashing
 * with tenant affinity.
 */
@Component
public class PartitionManager {

    private static final Logger log = LoggerFactory.getLogger(PartitionManager.class);
    private final int totalPartitions = 12;
    private final Map<Integer, String> partitionOwners = new ConcurrentHashMap<>();
    private final Map<String, Set<Integer>> nodePartitions = new ConcurrentHashMap<>();

    public void registerNode(String nodeId) {
        nodePartitions.computeIfAbsent(nodeId, k -> ConcurrentHashMap.newKeySet());
        rebalance();
        log.info("Node '{}' registered — partitions rebalanced", nodeId);
    }

    public void removeNode(String nodeId) {
        nodePartitions.remove(nodeId);
        rebalance();
        log.info("Node '{}' removed — partitions rebalanced", nodeId);
    }

    public String getOwner(int partitionId) {
        return partitionOwners.getOrDefault(partitionId, "unknown");
    }

    public int getPartition(String recordId, String tenantId) {
        // Consistent hashing: hash(tenantId + recordId) % totalPartitions
        int hash = Math.abs((tenantId + ":" + recordId).hashCode());
        return hash % totalPartitions;
    }

    private void rebalance() {
        List<String> nodes = new ArrayList<>(nodePartitions.keySet());
        if (nodes.isEmpty()) return;

        partitionOwners.clear();
        int idx = 0;
        for (int p = 0; p < totalPartitions; p++) {
            String owner = nodes.get(idx % nodes.size());
            partitionOwners.put(p, owner);
            idx++;
        }
    }
}
