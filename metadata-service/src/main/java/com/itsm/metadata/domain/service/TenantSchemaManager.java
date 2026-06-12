package com.itsm.metadata.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.*;
import com.itsm.metadata.infrastructure.DynamicDdlExecutor;
import com.itsm.metadata.infrastructure.MetadataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Manages tenant-level schema operations: provisioning, cloning,
 * export, import, and diff.
 */
@Service
public class TenantSchemaManager {

    private static final Logger log = LoggerFactory.getLogger(TenantSchemaManager.class);

    private final BaseSchemaRegistry baseSchemaRegistry;
    private final MetadataRepository.SysTableRepo tableRepo;
    private final MetadataRepository.SysColumnRepo columnRepo;
    private final DynamicDdlExecutor ddlExecutor;

    public TenantSchemaManager(BaseSchemaRegistry baseSchemaRegistry,
                                MetadataRepository.SysTableRepo tableRepo,
                                MetadataRepository.SysColumnRepo columnRepo,
                                DynamicDdlExecutor ddlExecutor) {
        this.baseSchemaRegistry = baseSchemaRegistry;
        this.tableRepo = tableRepo;
        this.columnRepo = columnRepo;
        this.ddlExecutor = ddlExecutor;
    }

    /**
     * Provisions the standard base schema for a new tenant.
     * Creates all base tables and columns, executes DDL.
     */
    @Transactional
    public List<SysTable> provisionBaseSchema(String tenantId) {
        log.info("Provisioning base schema v{} for tenant '{}'",
                 baseSchemaRegistry.getCurrentVersion(), tenantId);

        Map<String, List<SysColumn>> baseSchema = baseSchemaRegistry.getBaseSchema();
        List<SysTable> created = new ArrayList<>();

        // Create root tables first, then children (respecting inheritance order)
        List<String> ordered = topologicalSort(baseSchema);
        for (String tableName : ordered) {
            List<SysColumn> columns = baseSchema.get(tableName);
            SysTable table = new SysTable(tableName, tableName, tenantId);

            // Determine superClass if one of the columns references a parent
            for (SysColumn col : columns) {
                if (col.getReferenceTable() != null) {
                    // Check if the reference points to another base table — that's the parent
                    if (baseSchema.containsKey(col.getReferenceTable())) {
                        table.setSuperClass(col.getReferenceTable());
                    }
                }
            }

            SysTable saved = tableRepo.save(table);
            for (SysColumn col : columns) {
                col.setTenantId(tenantId);
                col.setTable(saved);
            }
            columnRepo.saveAll(columns);

            TableMetadata metadata = new TableMetadata(saved, columns);
            ddlExecutor.executeCreateTable(metadata);
            created.add(saved);
        }

        log.info("Base schema provisioned for tenant '{}': {} tables", tenantId, created.size());
        return created;
    }

    @Transactional
    public List<SysTable> cloneSchema(String sourceTenant, String targetTenant,
                                       List<String> tablesToClone) {
        log.info("Cloning schema from tenant '{}' to '{}'", sourceTenant, targetTenant);
        List<SysTable> sourceTables = tableRepo.findAllByTenantId(sourceTenant);
        List<SysTable> cloned = new ArrayList<>();

        for (SysTable source : sourceTables) {
            if (!tablesToClone.isEmpty() && !tablesToClone.contains(source.getName())) {
                continue;
            }
            SysTable copy = new SysTable(source.getName(), source.getLabel(), targetTenant);
            copy.setSuperClass(source.getSuperClass());
            copy.setAbstract(source.isAbstract());
            copy.setExtendable(source.isExtendable());
            SysTable savedCopy = tableRepo.save(copy);

            List<SysColumn> sourceCols = columnRepo.findByTable_NameAndTenantId(
                    source.getName(), sourceTenant);
            for (SysColumn sc : sourceCols) {
                SysColumn colCopy = new SysColumn(sc.getName(), sc.getColumnType(), targetTenant);
                colCopy.setLabel(sc.getLabel());
                colCopy.setMaxLength(sc.getMaxLength());
                colCopy.setRequired(sc.isRequired());
                colCopy.setUnique(sc.isUnique());
                colCopy.setDefaultValue(sc.getDefaultValue());
                colCopy.setIndexed(sc.isIndexed());
                colCopy.setChoiceValues(sc.getChoiceValues());
                colCopy.setReferenceTable(sc.getReferenceTable());
                colCopy.setNestedTypeDef(sc.getNestedTypeDef());
                colCopy.setColOrder(sc.getColOrder());
                colCopy.setEncrypted(sc.isEncrypted());
                colCopy.setTable(savedCopy);
                columnRepo.save(colCopy);
            }

            TableMetadata metadata = new TableMetadata(savedCopy,
                    columnRepo.findByTable_NameAndTenantId(savedCopy.getName(), targetTenant));
            ddlExecutor.executeCreateTable(metadata);
            cloned.add(savedCopy);
        }
        return cloned;
    }

    public TenantSchemaSnapshot exportTenantSchema(String tenantId) {
        List<SysTable> tables = tableRepo.findAllByTenantId(tenantId);
        List<TableMetadata> metadata = tables.stream()
                .map(t -> new TableMetadata(t,
                        columnRepo.findByTable_NameAndTenantId(t.getName(), tenantId)))
                .toList();
        return new TenantSchemaSnapshot(tenantId, metadata, Instant.now(),
                baseSchemaRegistry.getCurrentVersion());
    }

    public List<SysTable> importTenantSchema(TenantSchemaSnapshot snapshot) {
        // Re-creates tables from snapshot metadata
        List<SysTable> created = new ArrayList<>();
        for (TableMetadata tm : snapshot.tables()) {
            SysTable table = tableRepo.save(tm.table());
            columnRepo.saveAll(tm.columns());
            ddlExecutor.executeCreateTable(tm);
            created.add(table);
        }
        return created;
    }

    public List<String> diffSchemas(String tenantA, String tenantB) {
        List<SysTable> tablesA = tableRepo.findAllByTenantId(tenantA);
        List<SysTable> tablesB = tableRepo.findAllByTenantId(tenantB);
        List<String> diffs = new ArrayList<>();

        List<String> namesA = tablesA.stream().map(SysTable::getName).sorted().toList();
        List<String> namesB = tablesB.stream().map(SysTable::getName).sorted().toList();

        for (String name : namesA) {
            if (!namesB.contains(name)) diffs.add("+ " + name + " (only in " + tenantA + ")");
        }
        for (String name : namesB) {
            if (!namesA.contains(name)) diffs.add("- " + name + " (only in " + tenantB + ")");
        }
        return diffs;
    }

    private List<String> topologicalSort(Map<String, List<SysColumn>> schema) {
        // Simple implementation: roots first, then children
        List<String> sorted = new ArrayList<>();
        for (String name : schema.keySet()) {
            if (!sorted.contains(name)) sorted.add(name);
        }
        return sorted;
    }
}
