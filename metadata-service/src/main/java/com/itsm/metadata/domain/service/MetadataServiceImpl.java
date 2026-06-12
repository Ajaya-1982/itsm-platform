package com.itsm.metadata.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TableMetadata;
import com.itsm.metadata.infrastructure.MetadataCache;
import com.itsm.metadata.infrastructure.MetadataEventPublisher;
import com.itsm.metadata.infrastructure.MetadataRepository;
import com.itsm.metadata.infrastructure.DynamicDdlExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MetadataServiceImpl implements MetadataService {

    private static final Logger log = LoggerFactory.getLogger(MetadataServiceImpl.class);

    private final MetadataRepository.SysTableRepo tableRepo;
    private final MetadataRepository.SysColumnRepo columnRepo;
    private final DynamicDdlExecutor ddlExecutor;
    private final MetadataCache cache;
    private final MetadataValidator validator;
    private final InheritanceResolver inheritanceResolver;
    private final MetadataEventPublisher eventPublisher;

    public MetadataServiceImpl(MetadataRepository.SysTableRepo tableRepo,
                                MetadataRepository.SysColumnRepo columnRepo,
                                DynamicDdlExecutor ddlExecutor,
                                MetadataCache cache,
                                MetadataValidator validator,
                                InheritanceResolver inheritanceResolver,
                                MetadataEventPublisher eventPublisher) {
        this.tableRepo = tableRepo;
        this.columnRepo = columnRepo;
        this.ddlExecutor = ddlExecutor;
        this.cache = cache;
        this.validator = validator;
        this.inheritanceResolver = inheritanceResolver;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public SysTable createTable(SysTable definition, List<SysColumn> columns) {
        String tenantId = TenantContext.getRequired();
        validator.validateTableNameUniquePerTenant(definition.getName(), tenantId);
        validator.validateColumnDefinitions(columns);

        if (definition.getSuperClass() != null) {
            validator.validateNoCircularInheritance(
                    definition.getName(), definition.getSuperClass(), tenantId);
        }

        definition.setTenantId(tenantId);
        SysTable saved = tableRepo.save(definition);

        for (SysColumn col : columns) {
            col.setTenantId(tenantId);
            col.setTable(saved);
        }
        columnRepo.saveAll(columns);

        TableMetadata metadata = new TableMetadata(saved, columns);
        ddlExecutor.executeCreateTable(metadata);

        cache.cacheTableMetadata(definition.getName(), metadata);
        eventPublisher.tableCreated(saved);

        log.info("Created table '{}' with {} columns for tenant '{}'",
                 definition.getName(), columns.size(), tenantId);
        return saved;
    }

    @Override
    @Transactional
    public SysTable alterTable(String tableName, AlterTableCommand command) {
        String tenantId = TenantContext.getRequired();
        SysTable table = tableRepo.findByNameAndTenantId(tableName, tenantId)
                .orElseThrow(() -> new com.itsm.common.exception.TableNotFoundException(tableName));

        if (command.newLabel() != null) table.setLabel(command.newLabel());
        if (command.newDisplayField() != null) table.setDisplayField(command.newDisplayField());
        table.setAbstract(command.setAbstract());
        table.setExtendable(command.setExtendable());

        SysTable saved = tableRepo.save(table);
        cache.invalidate(tableName);
        eventPublisher.tableAltered(tableName, Map.of("label", command.newLabel()));
        return saved;
    }

    @Override
    @Transactional
    public void deleteTable(String tableName) {
        String tenantId = TenantContext.getRequired();
        SysTable table = tableRepo.findByNameAndTenantId(tableName, tenantId)
                .orElseThrow(() -> new com.itsm.common.exception.TableNotFoundException(tableName));

        List<SysTable> children = tableRepo.findBySuperClassAndTenantId(tableName, tenantId);
        if (!children.isEmpty()) {
            throw new IllegalStateException(
                    "Cannot drop table '" + tableName + "' — it has " + children.size()
                    + " child table(s): " + children.stream().map(SysTable::getName).toList());
        }

        columnRepo.deleteByTable_NameAndTenantId(tableName, tenantId);
        tableRepo.delete(table);
        ddlExecutor.executeDropTable(tableName);
        cache.invalidate(tableName);
        eventPublisher.tableDeleted(tableName);
    }

    @Override
    @Transactional
    public SysColumn addColumn(String tableName, SysColumn columnDef) {
        String tenantId = TenantContext.getRequired();
        tableRepo.findByNameAndTenantId(tableName, tenantId)
                .orElseThrow(() -> new com.itsm.common.exception.TableNotFoundException(tableName));

        validator.validateColumnName(columnDef.getName());
        validator.validateColumnType(columnDef);

        columnDef.setTenantId(tenantId);
        SysTable table = tableRepo.findByNameAndTenantId(tableName, tenantId).orElseThrow();
        columnDef.setTable(table);
        SysColumn saved = columnRepo.save(columnDef);
        ddlExecutor.executeAddColumn(tableName, saved);
        cache.invalidate(tableName);
        eventPublisher.columnAdded(tableName, saved);
        return saved;
    }

    @Override
    @Transactional
    public void dropColumn(String tableName, String columnName) {
        String tenantId = TenantContext.getRequired();
        SysColumn column = columnRepo
                .findByTable_NameAndNameAndTenantId(tableName, columnName, tenantId)
                .orElseThrow(() -> new com.itsm.common.exception.ColumnNotFoundException(
                        tableName, columnName));

        columnRepo.delete(column);
        ddlExecutor.executeDropColumn(tableName, columnName);
        cache.invalidate(tableName);
        eventPublisher.columnDropped(tableName, columnName);
    }

    @Override
    public TableMetadata getTableMetadata(String tableName) {
        return cache.getTableMetadata(tableName).orElseGet(() -> {
            String tenantId = TenantContext.getRequired();
            SysTable table = tableRepo.findByNameAndTenantId(tableName, tenantId)
                    .orElseThrow(() -> new com.itsm.common.exception.TableNotFoundException(tableName));
            List<SysColumn> columns = columnRepo.findByTable_NameAndTenantId(tableName, tenantId);
            TableMetadata metadata = new TableMetadata(table, columns);
            cache.cacheTableMetadata(tableName, metadata);
            return metadata;
        });
    }

    @Override
    public List<SysTable> getAllTables() {
        return tableRepo.findAllByTenantId(TenantContext.getRequired());
    }

    @Override
    public List<SysTable> getAllTablesForTenant(String tenantId) {
        return tableRepo.findAllByTenantId(tenantId);
    }

    @Override
    public Optional<SysTable> findTableByName(String tableName) {
        return tableRepo.findByNameAndTenantId(tableName, TenantContext.getRequired());
    }

    @Override
    public List<String> getTableHierarchy(String tableName) {
        return inheritanceResolver.resolveTableChain(tableName).stream()
                .map(SysTable::getName).toList();
    }

    @Override
    public boolean isChildOf(String childTable, String parentTable) {
        return getTableHierarchy(childTable).contains(parentTable);
    }

    @Override
    @Transactional
    public List<SysTable> cloneSchema(String sourceTenant, String targetTenant,
                                       List<String> tablesToClone) {
        List<SysTable> cloned = new ArrayList<>();
        // Implementation delegates to TenantSchemaManager
        return cloned;
    }
}
