package com.itsm.metadata.domain;

import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.service.BaseSchemaRegistry;
import com.itsm.metadata.domain.service.BaseSchemaRegistryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("BaseSchemaRegistry")
class BaseSchemaRegistryTest {

    private BaseSchemaRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new BaseSchemaRegistryImpl();
    }

    @Test
    @DisplayName("Should return current schema version 1")
    void shouldReturnCurrentVersion() {
        assertThat(registry.getCurrentVersion()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should define all standard base tables")
    void shouldDefineBaseTables() {
        Map<String, List<SysColumn>> schema = registry.getBaseSchema();

        assertThat(schema).containsKeys("task", "incident", "problem",
                "change_request", "group");
    }

    @Test
    @DisplayName("Task should be the root abstract table")
    void taskShouldBeRootTable() {
        List<SysColumn> taskCols = registry.getBaseTableDefinition("task");

        assertThat(taskCols).isNotEmpty();
        assertThat(taskCols.stream().map(SysColumn::getName))
                .contains("number", "short_description", "state", "priority");
    }

    @Test
    @DisplayName("Incident should have category and resolution fields")
    void incidentShouldHaveSpecificFields() {
        List<SysColumn> incidentCols = registry.getBaseTableDefinition("incident");

        assertThat(incidentCols.stream().map(SysColumn::getName))
                .contains("category", "impact", "urgency", "resolution");
    }

    @Test
    @DisplayName("Should return empty list for unknown table")
    void shouldReturnEmptyForUnknown() {
        List<SysColumn> unknown = registry.getBaseTableDefinition("nonexistent");
        assertThat(unknown).isEmpty();
    }
}
