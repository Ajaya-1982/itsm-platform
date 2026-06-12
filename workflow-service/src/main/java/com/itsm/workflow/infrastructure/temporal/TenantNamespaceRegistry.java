package com.itsm.workflow.infrastructure.temporal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Maps tenants to Temporal namespaces or task queues for workload
 * isolation.  Each tenant can have a dedicated task queue or share
 * a common queue with tenant_id in the workflow memo.
 */
@Component
public class TenantNamespaceRegistry {

    private static final Logger log = LoggerFactory.getLogger(TenantNamespaceRegistry.class);

    private final Map<String, String> tenantTaskQueues = new ConcurrentHashMap<>();
    private final String defaultQueue = "itsm-task-queue";

    /**
     * Returns the task queue for a given tenant.
     * Defaults to the shared queue unless a dedicated queue is registered.
     */
    public String getTaskQueue(String tenantId) {
        return tenantTaskQueues.getOrDefault(tenantId, defaultQueue);
    }

    /**
     * Registers a dedicated task queue for a tenant (MSP / enterprise).
     */
    public void registerTenantQueue(String tenantId, String taskQueue) {
        tenantTaskQueues.put(tenantId, taskQueue);
        log.info("Registered dedicated task queue '{}' for tenant '{}'",
                 taskQueue, tenantId);
    }

    /**
     * Removes a tenant's dedicated queue registration.
     */
    public void unregisterTenantQueue(String tenantId) {
        tenantTaskQueues.remove(tenantId);
    }
}
