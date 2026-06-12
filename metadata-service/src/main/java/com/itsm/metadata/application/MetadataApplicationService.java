package com.itsm.metadata.application;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.service.InheritanceResolver;
import com.itsm.metadata.domain.service.MetadataService;
import com.itsm.metadata.domain.service.TableHierarchyManager;
import com.itsm.metadata.infrastructure.DynamicDdlExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Application-layer orchestration service for metadata operations.
 * <p>
 * Coordinates domain services with infrastructure concerns (DDL execution,
 * event publishing, cache management) and translates between the command/
 * query objects used by the API layer and the domain model used internally.
 * </p>
 */
@Service
public class MetadataApplicationService {

    private static final Logger log = LoggerFactory.getLogger(MetadataApplicationService.class);

    private final MetadataService metadataService;
    private final InheritanceResolver inheritanceResolver;
    private final TableHierarchyManager hierarchyManager;
    private final DynamicDdlExecutor ddlExecutor;

    public MetadataApplicationService(MetadataService metadataService,
                                       InheritanceResolver inheritanceResolver,
                                       TableHierarchyManager hierarchyManager,
                                       DynamicDdlExecutor ddlExecutor) {
        this.metadataService = metadataService;
        this.inheritanceResolver = inheritanceResolver;
        this.hierarchyManager = hierarchyManager;
        this.ddlExecutor = ddlExecutor;
    }

    /**
     * Full orchestration for creating a table:
     * validate → create metadata → execute DDL → update cache → publish event.
     */
    @Transactional
    public CreateTableResponse createTable(CreateTableCommand command) {
        log.info("Creating table '{}' for tenant '{}'",
                 command.name(), TenantContext.getRequired());

        SysTable table = new SysTable(command.name(), command.label(), null);
        table.setSuperClass(command.superClass());
        table.setAbstract(command.isAbstract());
        table.setExtendable(command.isExtendable());
        table.setDisplayField(command.displayField());

        List<SysColumn> columns = command.columns().stream()
                .map(cd -> {
                    SysColumn col = new SysColumn(cd.name(), cd.columnType(), null);
                    col.setLabel(cd.label());
                    col.setMaxLength(cd.maxLength());
                    col.setRequired(cd.isRequired());
                    col.setUnique(cd.isUnique());
                    col.setDefaultValue(cd.defaultValue());
                    col.setIndexed(cd.isIndexed());
                    col.setChoiceValues(cd.choiceValues());
                    col.setReferenceTable(cd.referenceTable());
                    col.setNestedTypeDef(cd.nestedTypeDef());
                    col.setColOrder(cd.colOrder());
                    col.setEncrypted(cd.isEncrypted());
                    return col;
                }).toList();

        SysTable created = metadataService.createTable(table, columns);
        hierarchyManager.registerTable(created);

        return CreateTableResponse.success(
                created.getSysId(), created.getName(), created.getLabel(),
                created.getTenantId(), columns.size(),
                "CREATE TABLE \"" + created.getName() + "\" (...)" );
    }

    @Transactional
    public SysTable alterTable(AlterTableCommand command) {
        String tenantId = TenantContext.getRequired();
        log.info("Altering table '{}' for tenant '{}'", command.tableName(), tenantId);

        var alterCmd = new MetadataService.AlterTableCommand(
                command.newLabel(), command.newDisplayField(),
                command.setAbstract(), command.setExtendable());
        SysTable altered = metadataService.alterTable(command.tableName(), alterCmd);
        hierarchyManager.registerTable(altered);
        return altered;
    }

    @Transactional
    public SysColumn addColumn(AddColumnCommand command) {
        log.info("Adding column '{}' to table '{}'", command.columnName(), command.tableName());
        SysColumn col = new SysColumn(command.columnName(), command.columnType(), null);
        col.setLabel(command.label());
        col.setMaxLength(command.maxLength());
        col.setRequired(command.isRequired());
        col.setUnique(command.isUnique());
        col.setDefaultValue(command.defaultValue());
        col.setIndexed(command.isIndexed());
        col.setChoiceValues(command.choiceValues());
        col.setReferenceTable(command.referenceTable());
        col.setNestedTypeDef(command.nestedTypeDef());
        col.setColOrder(command.colOrder());
        col.setEncrypted(command.isEncrypted());
        return metadataService.addColumn(command.tableName(), col);
    }

    @Transactional
    public void dropColumn(DropColumnCommand command) {
        log.info("Dropping column '{}' from table '{}'", command.columnName(), command.tableName());
        metadataService.dropColumn(command.tableName(), command.columnName());
    }

    public TableQueryResult getTable(GetTableQuery query) {
        var metadata = metadataService.getTableMetadata(query.tableName());
        var result = TableQueryResult.from(metadata.table(), metadata.columns());

        if (query.includeHierarchy()) {
            List<String> hierarchy = inheritanceResolver.resolveTableChain(query.tableName())
                    .stream().map(SysTable::getName).toList();
            result = result.withHierarchy(hierarchy);
        }
        if (query.includeChildren()) {
            List<String> children = inheritanceResolver.getChildTables(query.tableName())
                    .stream().map(SysTable::getName).toList();
            result = result.withChildren(children);
        }
        return result;
    }
}
