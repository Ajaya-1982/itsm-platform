package com.itsm.metadata.domain.service;

import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Hard-coded base schema for platform-standard tables.
 * <p>
 * In production this would load from a DSL file or a versioned
 * configuration store.  The version number increments when the
 * platform schema evolves.
 * </p>
 */
@Component
public class BaseSchemaRegistryImpl implements BaseSchemaRegistry {

    private static final int CURRENT_VERSION = 1;

    @Override
    public int getCurrentVersion() {
        return CURRENT_VERSION;
    }

    @Override
    public Map<String, List<SysColumn>> getBaseSchema() {
        Map<String, List<SysColumn>> schema = new LinkedHashMap<>();

        // ── Task (abstract root) ──────────────────────────────────
        schema.put("task", List.of(
                col("number", ColumnType.STRING).setMaxLength(40).setIndexed(true).build(),
                col("short_description", ColumnType.STRING).setMaxLength(255).build(),
                col("description", ColumnType.STRING).setMaxLength(4000).build(),
                col("state", ColumnType.CHOICE)
                        .setChoiceValues("[\"New\",\"In Progress\",\"On Hold\",\"Resolved\",\"Closed\",\"Cancelled\"]")
                        .build(),
                col("priority", ColumnType.CHOICE)
                        .setChoiceValues("[\"1 - Critical\",\"2 - High\",\"3 - Moderate\",\"4 - Low\",\"5 - Planning\"]")
                        .build(),
                col("assignment_group", ColumnType.REFERENCE)
                        .setReferenceTable("group").build(),
                col("assigned_to", ColumnType.REFERENCE)
                        .setReferenceTable("user").build()
        ));

        // ── Incident extends Task ────────────────────────────────
        schema.put("incident", List.of(
                col("category", ColumnType.CHOICE)
                        .setChoiceValues("[\"Hardware\",\"Software\",\"Network\",\"Access\",\"Other\"]")
                        .build(),
                col("impact", ColumnType.CHOICE)
                        .setChoiceValues("[\"1 - Enterprise\",\"2 - Department\",\"3 - Individual\"]")
                        .build(),
                col("urgency", ColumnType.CHOICE)
                        .setChoiceValues("[\"1 - Critical\",\"2 - High\",\"3 - Medium\",\"4 - Low\"]")
                        .build(),
                col("resolution", ColumnType.STRING).setMaxLength(4000).build(),
                col("resolved_at", ColumnType.DATETIME).build()
        ));

        // ── Problem extends Task ─────────────────────────────────
        schema.put("problem", List.of(
                col("root_cause", ColumnType.STRING).setMaxLength(4000).build(),
                col("workaround", ColumnType.STRING).setMaxLength(4000).build(),
                col("related_incidents", ColumnType.NESTED_ARRAY).build()
        ));

        // ── ChangeRequest extends Task ───────────────────────────
        schema.put("change_request", List.of(
                col("change_type", ColumnType.CHOICE)
                        .setChoiceValues("[\"Normal\",\"Standard\",\"Emergency\"]")
                        .build(),
                col("risk_level", ColumnType.CHOICE)
                        .setChoiceValues("[\"High\",\"Medium\",\"Low\"]")
                        .build(),
                col("implementation_plan", ColumnType.STRING).setMaxLength(4000).build(),
                col("rollback_plan", ColumnType.STRING).setMaxLength(4000).build(),
                col("planned_start", ColumnType.DATETIME).build(),
                col("planned_end", ColumnType.DATETIME).build()
        ));

        // ── Group ────────────────────────────────────────────────
        schema.put("group", List.of(
                col("name", ColumnType.STRING).setMaxLength(128).setIndexed(true).build(),
                col("description", ColumnType.STRING).setMaxLength(1000).build(),
                col("manager", ColumnType.REFERENCE).setReferenceTable("user").build(),
                col("type", ColumnType.CHOICE)
                        .setChoiceValues("[\"IT Support\",\"Development\",\"Operations\",\"Security\",\"Management\"]")
                        .build()
        ));

        return schema;
    }

    @Override
    public List<SysColumn> getBaseTableDefinition(String tableName) {
        return getBaseSchema().getOrDefault(tableName, List.of());
    }

    @Override
    public SchemaDiff diff(int fromVersion, int toVersion) {
        // Simplified — in production this would compare serialised schema versions
        return new SchemaDiff(List.of(), List.of(), Map.of(), Map.of());
    }

    // ─── Helper ──────────────────────────────────────────────────

    private ColumnBuilder col(String name, ColumnType type) {
        return new ColumnBuilder(name, type);
    }

    private static class ColumnBuilder {
        private final String name;
        private final ColumnType type;
        private Integer maxLength;
        private String choiceValues;
        private String referenceTable;
        private boolean indexed;

        ColumnBuilder(String name, ColumnType type) {
            this.name = name;
            this.type = type;
        }

        ColumnBuilder setMaxLength(int len) { this.maxLength = len; return this; }
        ColumnBuilder setChoiceValues(String vals) { this.choiceValues = vals; return this; }
        ColumnBuilder setReferenceTable(String ref) { this.referenceTable = ref; return this; }
        ColumnBuilder setIndexed(boolean idx) { this.indexed = idx; return this; }

        SysColumn build() {
            SysColumn c = new SysColumn(name, type, "default");
            if (maxLength != null) c.setMaxLength(maxLength);
            if (choiceValues != null) c.setChoiceValues(choiceValues);
            if (referenceTable != null) c.setReferenceTable(referenceTable);
            c.setIndexed(indexed);
            return c;
        }
    }
}
