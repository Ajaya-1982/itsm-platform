package com.itsm.metadata.infrastructure;

import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TableMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("DynamicDdlExecutor")
class DynamicDdlExecutorTest {

    private DynamicDdlExecutor executor;

    @BeforeEach
    void setUp() {
        // Unit test — no real JdbcTemplate needed for DDL generation
        executor = new DynamicDdlExecutor(null);
    }

    @Test
    @DisplayName("Should generate valid CREATE TABLE DDL with system columns")
    void shouldBuildCreateTableDdl() {
        SysTable table = new SysTable("incident", "Incident", "test-tenant");
        SysColumn col1 = new SysColumn("priority", ColumnType.CHOICE, "test-tenant");
        SysColumn col2 = new SysColumn("assigned_to", ColumnType.REFERENCE, "test-tenant");
        col2.setReferenceTable("user");

        TableMetadata metadata = new TableMetadata(table, List.of(col1, col2));
        String ddl = executor.buildCreateTableDdl(metadata);

        assertThat(ddl).contains("CREATE TABLE \"incident\"");
        assertThat(ddl).contains("sys_id");
        assertThat(ddl).contains("tenant_id");
        assertThat(ddl).contains("sys_created_on");
        assertThat(ddl).contains("sys_version");
        assertThat(ddl).contains("\"priority\"");
        assertThat(ddl).contains("\"assigned_to\"");
        assertThat(ddl).contains("PRIMARY KEY");
    }

    @Test
    @DisplayName("Should include NOT NULL for required columns")
    void shouldIncludeNotNullConstraint() {
        SysTable table = new SysTable("test", "Test", "test-tenant");
        SysColumn col = new SysColumn("email", ColumnType.STRING, "test-tenant");
        col.setRequired(true);
        col.setMaxLength(255);

        String ddl = executor.buildCreateTableDdl(
                new TableMetadata(table, List.of(col)));

        assertThat(ddl).contains("NOT NULL");
    }

    @Test
    @DisplayName("Should use JSONB for nested types")
    void shouldUseJsonbForNested() {
        SysTable table = new SysTable("test", "Test", "test-tenant");
        SysColumn nested = new SysColumn("address", ColumnType.NESTED_OBJECT, "test-tenant");

        String ddl = executor.buildCreateTableDdl(
                new TableMetadata(table, List.of(nested)));

        assertThat(ddl).contains("JSONB");
    }

    @Test
    @DisplayName("Should generate GIN index for JSONB columns")
    void shouldBuildGinIndex() {
        SysColumn col = new SysColumn("data", ColumnType.JSON, "test-tenant");
        String ddl = executor.buildIndexDdl("my_table", col);

        assertThat(ddl).contains("USING GIN");
        assertThat(ddl).contains("\"data\"");
        assertThat(ddl).contains("idx_my_table_data");
    }
}
