package com.itsm.security.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.RowLevelFilter;
import com.itsm.security.domain.model.SecurityContext;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Translates row-level security DSL expressions into SQL WHERE clause
 * fragments that are injected into dynamic-table queries.
 * <p>
 * Example translation:
 * <pre>
 *   DSL: "assignmentGroup in user.groups"
 *   SQL: "assignment_group = ANY(?)"  ← parameter: user's groups
 * </pre>
 * </p>
 * <p>
 * The tenant_id filter is ALWAYS prepended as the first WHERE condition
 * before any row-level security filters.
 * </p>
 */
@Service
public class RowLevelSecurityService {

    private final SecurityRepository.RowLevelFilterRepo filterRepo;

    public RowLevelSecurityService(SecurityRepository.RowLevelFilterRepo filterRepo) {
        this.filterRepo = filterRepo;
    }

    /**
     * Builds the combined SQL WHERE clause fragment for row-level
     * security on the given table and operation.
     * <p>
     * Returns an SQL fragment like:
     * {@code "AND (assignment_group = ANY(?)) AND (department = ?)"}
     * or empty string if no filters apply.
     * </p>
     */
    public String buildRowLevelFilter(String tableName, String operation,
                                       SecurityContext context) {
        String tenantId = TenantContext.getRequired();
        List<RowLevelFilter> filters = filterRepo
                .findByTargetTableAndOperationAndIsActiveTrueAndTenantId(
                        tableName, operation, tenantId);

        if (filters.isEmpty()) return "";

        // Sort by priority (lower number = applied first)
        filters.sort(Comparator.comparingInt(RowLevelFilter::getPriority));

        List<String> clauses = new ArrayList<>();
        for (RowLevelFilter filter : filters) {
            String sql = expandDslToSql(filter.getDslExpression(), context);
            if (sql != null && !sql.isBlank()) {
                clauses.add("(" + sql + ")");
            }
        }

        if (clauses.isEmpty()) return "";
        return " AND " + String.join(" AND ", clauses);
    }

    /**
     * Expands a row-level security DSL expression into a SQL fragment.
     * <p>
     * Supported patterns:
     * <ul>
     *   <li>{@code field in user.groups} → {@code field = ANY(?)}</li>
     *   <li>{@code field == user.id} → {@code field = ?}</li>
     *   <li>{@code field == user.tenantId} → {@code field = ?}</li>
     * </ul>
     */
    public String expandDslToSql(String dslExpression, SecurityContext context) {
        if (dslExpression == null || dslExpression.isBlank()) return null;

        // Pattern: "assignmentGroup in user.groups"
        if (dslExpression.matches("\\w+\\s+in\\s+user\\.groups")) {
            String field = dslExpression.split("\\s+")[0];
            return camelToSnake(field) + " = ANY(:userGroups)";
        }

        // Pattern: "assignedTo == user.id"
        if (dslExpression.matches("\\w+\\s*==\\s*user\\.id")) {
            String field = dslExpression.split("\\s*==\\s*")[0].trim();
            return camelToSnake(field) + " = :userId";
        }

        // Pattern: "field == user.tenantId"
        if (dslExpression.matches("\\w+\\s*==\\s*user\\.tenantId")) {
            String field = dslExpression.split("\\s*==\\s*")[0].trim();
            return camelToSnake(field) + " = :userTenantId";
        }

        // Default: return the expression as-is (already SQL)
        return dslExpression;
    }

    private String camelToSnake(String camel) {
        return camel.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
}
