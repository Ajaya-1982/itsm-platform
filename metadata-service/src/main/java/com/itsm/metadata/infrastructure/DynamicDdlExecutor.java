package com.itsm.metadata.infrastructure;

import com.itsm.common.tenant.TenantContext;
import com.itsm.metadata.domain.model.ColumnType;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TableMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Executes DDL statements against PostgreSQL for dynamic tables.
 * <p>
 * Generates and executes {@code CREATE TABLE}, {@code ALTER TABLE},
 * and {@code DROP TABLE} statements based on {@link TableMetadata}.
 * Every generated table automatically includes the standard system
 * columns ({@code sys_id}, {@code tenant_id}, audit fields, version).
 * </p>
 */
@Component
public class DynamicDdlExecutor {

    private static final Logger log = LoggerFactory.getLogger(DynamicDdlExecutor.class);

    private final JdbcTemplate jdbcTemplate;

    public DynamicDdlExecutor(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Generates and executes CREATE TABLE for the given metadata.
     */
    @Transactional
    public void executeCreateTable(TableMetadata metadata) {
        String tableName = metadata.tableName();
        String ddl = buildCreateTableDdl(metadata);
        log.info("Executing DDL for table '{}':\n{}", tableName, ddl);
        jdbcTemplate.execute(ddl);
        log.info("Table '{}' created successfully", tableName);
    }

    /**
     * Generates ALTER TABLE for adding a new column.
     */
    @Transactional
    public void executeAddColumn(String tableName, SysColumn column) {
        String ddl = "ALTER TABLE \"" + tableName + "\" ADD COLUMN "
                     + column.toDdlFragment();
        log.info("Executing DDL: {}", ddl);
        jdbcTemplate.execute(ddl);
    }

    /**
     * Generates ALTER TABLE for dropping a column.
     */
    @Transactional
    public void executeDropColumn(String tableName, String columnName) {
        String ddl = "ALTER TABLE \"" + tableName + "\" DROP COLUMN \""
                     + columnName + "\"";
        log.info("Executing DDL: {}", ddl);
        jdbcTemplate.execute(ddl);
    }

    /**
     * Drops the table.
     */
    @Transactional
    public void executeDropTable(String tableName) {
        String ddl = "DROP TABLE IF EXISTS \"" + tableName + "\" CASCADE";
        log.info("Executing DDL: {}", ddl);
        jdbcTemplate.execute(ddl);
    }

    /**
     * Executes ALTER TABLE for table-level changes (rename, etc.).
     */
    @Transactional
    public void executeAlterTable(String tableName, String alterClause) {
        String ddl = "ALTER TABLE \"" + tableName + "\" " + alterClause;
        log.info("Executing DDL: {}", ddl);
        jdbcTemplate.execute(ddl);
    }

    /**
     * Checks whether a table exists in the current schema.
     */
    public boolean tableExists(String tableName) {
        String sql = "SELECT COUNT(*) FROM information_schema.tables "
                     + "WHERE table_schema = 'public' AND table_name = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
        return count != null && count > 0;
    }

    /**
     * Builds the complete CREATE TABLE DDL from metadata.
     */
    public String buildCreateTableDdl(TableMetadata metadata) {
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE \"").append(metadata.tableName()).append("\" (\n");

        // System columns
        sb.append("    sys_id          VARCHAR(32)    PRIMARY KEY,\n");
        sb.append("    tenant_id       VARCHAR(32)    NOT NULL,\n");
        sb.append("    sys_created_on  TIMESTAMPTZ    NOT NULL DEFAULT NOW(),\n");
        sb.append("    sys_created_by  VARCHAR(128),\n");
        sb.append("    sys_updated_on  TIMESTAMPTZ    NOT NULL DEFAULT NOW(),\n");
        sb.append("    sys_updated_by  VARCHAR(128),\n");
        sb.append("    sys_version     BIGINT         NOT NULL DEFAULT 0");

        // User-defined columns
        for (SysColumn col : metadata.allColumns()) {
            sb.append(",\n    ");
            sb.append(col.toDdlFragment());
        }

        sb.append("\n)");
        return sb.toString();
    }

    /**
     * Builds CREATE INDEX DDL for the given column.
     */
    public String buildIndexDdl(String tableName, SysColumn column) {
        String idxName = "idx_" + tableName + "_" + column.getName();
        if (column.isUnique()) {
            return "CREATE UNIQUE INDEX \"" + idxName + "\" ON \""
                   + tableName + "\" (\"" + column.getName() + "\")";
        }
        if (column.getColumnType().isNested()) {
            return "CREATE INDEX \"" + idxName + "\" ON \""
                   + tableName + "\" USING GIN (\"" + column.getName() + "\")";
        }
        return "CREATE INDEX \"" + idxName + "\" ON \""
               + tableName + "\" (\"" + column.getName() + "\")";
    }
}
