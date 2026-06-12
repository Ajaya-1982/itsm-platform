package com.itsm.metadata.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.infrastructure.MetadataCache;
import com.itsm.metadata.infrastructure.MetadataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the inheritance-hierarchy tree for dynamic tables.
 * <p>
 * Caches the parent→children relationship so that queries against a
 * parent table (e.g. {@code Task}) can efficiently discover all child
 * tables ({@code Incident, Problem, ChangeRequest, ...}) without
 * repeatedly hitting the database.
 * </p>
 * <p>
 * The hierarchy is rebuilt lazily on cache miss and eagerly invalidated
 * when a table is created, altered, or dropped.
 * </p>
 */
@Component
public class TableHierarchyManager {

    private static final Logger log = LoggerFactory.getLogger(TableHierarchyManager.class);

    private final MetadataRepository.SysTableRepo tableRepo;
    private final MetadataCache cache;

    public TableHierarchyManager(MetadataRepository.SysTableRepo tableRepo,
                                  MetadataCache cache) {
        this.tableRepo = tableRepo;
        this.cache = cache;
    }

    /**
     * Registers a newly-created table in the hierarchy cache.
     */
    public void registerTable(SysTable table) {
        log.debug("Registering table '{}' in hierarchy for tenant '{}'",
                  table.getName(), table.getTenantId());
        cache.invalidate(table.getName());
        if (table.getSuperClass() != null) {
            cache.invalidate(table.getSuperClass());
        }
    }

    /**
     * Removes a table from the hierarchy cache.
     */
    public void unregisterTable(String tableName, String tenantId) {
        log.debug("Unregistering table '{}' from hierarchy for tenant '{}'",
                  tableName, tenantId);
        cache.invalidate(tableName);
    }

    /**
     * Rebuilds the entire hierarchy cache for the current tenant.
     */
    public void rebuildHierarchyCache() {
        String tenantId = TenantContext.getRequired();
        log.info("Rebuilding hierarchy cache for tenant '{}'", tenantId);
        List<SysTable> allTables = tableRepo.findAllByTenantId(tenantId);
        cache.invalidateTenant(tenantId);

        // Pre-populate inheritance chains for all tables
        for (SysTable table : allTables) {
            List<SysTable> chain = resolveChain(table, allTables);
            cache.cacheInheritanceTree(table.getName(), chain);
        }
    }

    /**
     * Rebuilds the hierarchy cache for a specific tenant (admin operation).
     */
    public void rebuildTenantHierarchy(String tenantId) {
        log.info("Rebuilding hierarchy cache for tenant '{}'", tenantId);
        List<SysTable> allTables = tableRepo.findAllByTenantId(tenantId);
        cache.invalidateTenant(tenantId);
        for (SysTable table : allTables) {
            List<SysTable> chain = resolveChain(table, allTables);
            cache.cacheInheritanceTree(table.getName(), chain);
        }
    }

    /**
     * Returns the complete hierarchy as an adjacency tree.
     */
    public HierarchyNode getHierarchyTree() {
        String tenantId = TenantContext.getRequired();
        List<SysTable> allTables = tableRepo.findAllByTenantId(tenantId);

        Map<String, HierarchyNode> nodeMap = new LinkedHashMap<>();
        List<HierarchyNode> roots = new ArrayList<>();

        for (SysTable table : allTables) {
            nodeMap.put(table.getName(), new HierarchyNode(table.getName(), table.getLabel()));
        }
        for (SysTable table : allTables) {
            if (table.getSuperClass() != null && nodeMap.containsKey(table.getSuperClass())) {
                nodeMap.get(table.getSuperClass()).addChild(nodeMap.get(table.getName()));
            } else if (table.getSuperClass() == null || table.getSuperClass().isBlank()) {
                roots.add(nodeMap.get(table.getName()));
            }
        }
        return new HierarchyNode("__root__", "All Tables", roots);
    }

    private List<SysTable> resolveChain(SysTable leaf, List<SysTable> allTables) {
        List<SysTable> chain = new ArrayList<>();
        SysTable current = leaf;
        Set<String> visited = new HashSet<>();
        while (current != null && visited.add(current.getName())) {
            chain.add(current);
            String superClass = current.getSuperClass();
            if (superClass == null || superClass.isBlank()) break;
            SysTable parent = allTables.stream()
                    .filter(t -> t.getName().equals(superClass))
                    .findFirst().orElse(null);
            current = parent;
        }
        return chain;
    }

    /**
     * Tree node for the hierarchy representation.
     */
    public static class HierarchyNode {
        private final String name;
        private final String label;
        private final List<HierarchyNode> children;

        public HierarchyNode(String name, String label) {
            this(name, label, new ArrayList<>());
        }

        public HierarchyNode(String name, String label, List<HierarchyNode> children) {
            this.name = name;
            this.label = label != null ? label : name;
            this.children = children;
        }

        public void addChild(HierarchyNode child) { children.add(child); }

        public String getName() { return name; }
        public String getLabel() { return label; }
        public List<HierarchyNode> getChildren() { return Collections.unmodifiableList(children); }
        public boolean isLeaf() { return children.isEmpty(); }
    }
}
