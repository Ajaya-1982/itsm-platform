package com.itsm.metadata.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TableMetadata;
import com.itsm.metadata.domain.service.InheritanceResolver;
import com.itsm.metadata.domain.service.MetadataService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/metadata") @TenantScoped
public class MetadataController {

    private final MetadataService metadataService;
    private final InheritanceResolver inheritanceResolver;

    public MetadataController(MetadataService metadataService,
                               InheritanceResolver inheritanceResolver) {
        this.metadataService = metadataService;
        this.inheritanceResolver = inheritanceResolver;
    }

    @PostMapping("/tables")
    public ResponseEntity<SysTable> createTable(@RequestBody @Valid CreateTableRequest request) {
        SysTable table = new SysTable(request.name(), request.label(), TenantContext.getRequired());
        table.setSuperClass(request.superClass());
        table.setAbstract(request.isAbstract());
        table.setExtendable(request.isExtendable());
        table.setDisplayField(request.displayField());
        List<SysColumn> columns = request.columns().stream().map(this::toSysColumn).toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(metadataService.createTable(table, columns));
    }

    @GetMapping("/tables")
    public ResponseEntity<List<SysTable>> listAllTables() {
        return ResponseEntity.ok(metadataService.getAllTables());
    }

    @GetMapping("/tables/{name}")
    public ResponseEntity<TableMetadata> getTable(@PathVariable String name) {
        return ResponseEntity.ok(metadataService.getTableMetadata(name));
    }

    @PutMapping("/tables/{name}")
    public ResponseEntity<SysTable> alterTable(@PathVariable String name,
                                                @RequestBody AlterTableRequest request) {
        var cmd = new MetadataService.AlterTableCommand(request.label(), request.displayField(),
                request.isAbstract(), request.isExtendable());
        return ResponseEntity.ok(metadataService.alterTable(name, cmd));
    }

    @DeleteMapping("/tables/{name}")
    public ResponseEntity<Void> dropTable(@PathVariable String name) {
        metadataService.deleteTable(name); return ResponseEntity.noContent().build();
    }

    @PostMapping("/tables/{name}/columns")
    public ResponseEntity<SysColumn> addColumn(@PathVariable String name,
                                                @RequestBody ColumnRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(metadataService.addColumn(name, toSysColumn(request)));
    }

    @DeleteMapping("/tables/{name}/columns/{col}")
    public ResponseEntity<Void> dropColumn(@PathVariable String name,
                                            @PathVariable("col") String colName) {
        metadataService.dropColumn(name, colName); return ResponseEntity.noContent().build();
    }

    @GetMapping("/tables/{name}/hierarchy")
    public ResponseEntity<List<String>> getHierarchy(@PathVariable String name) {
        return ResponseEntity.ok(metadataService.getTableHierarchy(name));
    }

    @GetMapping("/tables/{name}/children")
    public ResponseEntity<List<String>> getChildren(@PathVariable String name) {
        List<SysTable> children = inheritanceResolver.getChildTables(name);
        return ResponseEntity.ok(children.stream().map(SysTable::getName).toList());
    }

    @PostMapping("/tables/{name}/indexes")
    public ResponseEntity<Map<String, String>> createIndex(@PathVariable String name,
                                                            @RequestBody Map<String, Object> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("status", "created"));
    }

    @GetMapping("/tables/{name}/indexes")
    public ResponseEntity<List<Map<String, String>>> listIndexes(@PathVariable String name) {
        return ResponseEntity.ok(List.of());
    }

    @DeleteMapping("/tables/{name}/indexes/{idx}")
    public ResponseEntity<Void> dropIndex(@PathVariable String name,
                                           @PathVariable("idx") String indexName) {
        return ResponseEntity.noContent().build();
    }

    private SysColumn toSysColumn(ColumnRequest req) {
        SysColumn col = new SysColumn(req.name(),
                ColumnType.valueOf(req.columnType()), TenantContext.getRequired());
        col.setLabel(req.label()); col.setMaxLength(req.maxLength());
        col.setRequired(req.isRequired()); col.setUnique(req.isUnique());
        col.setDefaultValue(req.defaultValue()); col.setIndexed(req.isIndexed());
        col.setChoiceValues(req.choiceValues()); col.setReferenceTable(req.referenceTable());
        col.setNestedTypeDef(req.nestedTypeDef()); col.setColOrder(req.colOrder());
        col.setEncrypted(req.isEncrypted()); return col;
    }

    public record CreateTableRequest(String name, String label, String superClass,
            boolean isAbstract, boolean isExtendable, String displayField,
            List<ColumnRequest> columns) {}
    public record AlterTableRequest(String label, String displayField,
            boolean isAbstract, boolean isExtendable) {}
    public record ColumnRequest(String name, String label, String columnType,
            Integer maxLength, boolean isRequired, boolean isUnique, String defaultValue,
            boolean isIndexed, String choiceValues, String referenceTable,
            String nestedTypeDef, int colOrder, boolean isEncrypted) {}
}
