package com.itsm.metadata.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.infrastructure.MetadataRepository;
import com.itsm.metadata.infrastructure.MetadataCache;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class InheritanceResolverImpl implements InheritanceResolver {

    private final MetadataRepository.SysTableRepo tableRepo;
    private final MetadataRepository.SysColumnRepo columnRepo;
    private final MetadataCache cache;

    public InheritanceResolverImpl(MetadataRepository.SysTableRepo tableRepo,
                                    MetadataRepository.SysColumnRepo columnRepo,
                                    MetadataCache cache) {
        this.tableRepo = tableRepo;
        this.columnRepo = columnRepo;
        this.cache = cache;
    }

    @Override
    public List<SysColumn> resolveAllColumns(String tableName) {
        String tenantId = TenantContext.getRequired();
        List<SysTable> chain = resolveTableChain(tableName);

        // Walk from root to leaf so child columns override parent columns by name
        Map<String, SysColumn> resolved = new LinkedHashMap<>();
        for (int i = chain.size() - 1; i >= 0; i--) {
            SysTable ancestor = chain.get(i);
            List<SysColumn> ancestorCols = columnRepo
                    .findByTable_NameAndTenantId(ancestor.getName(), tenantId);
            for (SysColumn col : ancestorCols) {
                resolved.put(col.getName(), col);
            }
        }
        return List.copyOf(resolved.values());
    }

    @Override
    public List<SysTable> resolveTableChain(String tableName) {
        String tenantId = TenantContext.getRequired();

        return cache.getInheritanceTree(tableName).orElseGet(() -> {
            List<SysTable> chain = new ArrayList<>();
            SysTable current = tableRepo.findByNameAndTenantId(tableName, tenantId).orElse(null);
            while (current != null) {
                chain.add(current);
                if (current.getSuperClass() == null || current.getSuperClass().isBlank()) {
                    break;
                }
                SysTable next = tableRepo.findByNameAndTenantId(
                        current.getSuperClass(), tenantId).orElse(null);
                if (next == null || next.getName().equals(current.getName())) break;
                current = next;
            }
            cache.cacheInheritanceTree(tableName, chain);
            return chain;
        });
    }

    @Override
    public SysTable resolveCommonAncestor(String tableA, String tableB) {
        List<SysTable> chainA = resolveTableChain(tableA);
        List<SysTable> chainB = resolveTableChain(tableB);
        for (SysTable a : chainA) {
            for (SysTable b : chainB) {
                if (a.getName().equals(b.getName())) return a;
            }
        }
        return null;
    }

    @Override
    public List<SysTable> getChildTables(String parentTableName) {
        String tenantId = TenantContext.getRequired();
        return tableRepo.findBySuperClassAndTenantId(parentTableName, tenantId);
    }
}
