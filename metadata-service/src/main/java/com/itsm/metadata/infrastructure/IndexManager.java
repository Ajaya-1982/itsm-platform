package com.itsm.metadata.infrastructure;

import com.itsm.metadata.domain.model.SysIndex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Manages dynamic index creation and removal.
 */
@Component
public class IndexManager {

    private static final Logger log = LoggerFactory.getLogger(IndexManager.class);
    private final JdbcTemplate jdbcTemplate;

    public IndexManager(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createIndex(SysIndex index) {
        String idxName = "idx_" + index.getTableName() + "_" + index.getColumns().hashCode();
        String unique = index.isUnique() ? "UNIQUE " : "";
        String using = "USING " + index.getIndexType() + " ";
        String ddl = "CREATE " + unique + "INDEX \"" + idxName + "\" ON \""
                     + index.getTableName() + "\" " + using + "(" + index.getColumns() + ")";
        log.info("Creating index: {}", ddl);
        jdbcTemplate.execute(ddl);
    }

    public void dropIndex(String tableName, String indexName) {
        String ddl = "DROP INDEX IF EXISTS \"" + indexName + "\"";
        log.info("Dropping index: {}", ddl);
        jdbcTemplate.execute(ddl);
    }

    public void buildGinIndex(String tableName, String column) {
        String idxName = "idx_" + tableName + "_" + column + "_gin";
        String ddl = "CREATE INDEX \"" + idxName + "\" ON \""
                     + tableName + "\" USING GIN (\"" + column + "\")";
        jdbcTemplate.execute(ddl);
    }

    public void buildGistIndex(String tableName, String geoColumn) {
        String idxName = "idx_" + tableName + "_" + geoColumn + "_gist";
        String ddl = "CREATE INDEX \"" + idxName + "\" ON \""
                     + tableName + "\" USING GIST (\"" + geoColumn + "\")";
        jdbcTemplate.execute(ddl);
    }

    public void buildExpressionIndex(String tableName, String expression) {
        String idxName = "idx_" + tableName + "_expr_" + Math.abs(expression.hashCode());
        String ddl = "CREATE INDEX \"" + idxName + "\" ON \""
                     + tableName + "\" (" + expression + ")";
        jdbcTemplate.execute(ddl);
    }
}
