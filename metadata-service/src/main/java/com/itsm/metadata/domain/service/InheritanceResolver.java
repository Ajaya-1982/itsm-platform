package com.itsm.metadata.domain.service;

import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;

import java.util.List;

/**
 * Resolves table-inheritance chains.
 * <p>
 * When table {@code Incident extends Task}, queries against
 * {@code Incident} must include columns from {@code Task}.
 * This service resolves the full column set and the ancestor chain,
 * applying the rule that child columns override parent columns
 * of the same name.
 * </p>
 */
public interface InheritanceResolver {

    /**
     * Returns all columns for {@code tableName}, including those
     * inherited from ancestor tables.  Child columns of the same
     * name shadow parent columns.
     */
    List<SysColumn> resolveAllColumns(String tableName);

    /**
     * Returns the inheritance chain ordered from child to root
     * (e.g. ["incident", "task"]).
     */
    List<SysTable> resolveTableChain(String tableName);

    /**
     * Finds the most-specific common ancestor of two tables.
     * Returns {@code null} if they share no ancestor.
     */
    SysTable resolveCommonAncestor(String tableA, String tableB);

    /**
     * Returns all direct children of {@code parentTableName}.
     */
    List<SysTable> getChildTables(String parentTableName);
}
