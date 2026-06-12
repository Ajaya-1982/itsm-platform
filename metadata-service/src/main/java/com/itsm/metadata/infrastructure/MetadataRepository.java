package com.itsm.metadata.infrastructure;

import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysIndex;
import com.itsm.metadata.domain.model.SysRelationship;
import com.itsm.metadata.domain.model.SysTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repositories for the system metadata tables.
 * All queries are tenant-scoped at the service layer.
 */
@Repository
public interface MetadataRepository {

    interface SysTableRepo extends JpaRepository<SysTable, String> {
        Optional<SysTable> findByNameAndTenantId(String name, String tenantId);
        List<SysTable> findAllByTenantId(String tenantId);
        List<SysTable> findBySuperClassAndTenantId(String superClass, String tenantId);
        boolean existsByNameAndTenantId(String name, String tenantId);
        void deleteByNameAndTenantId(String name, String tenantId);
    }

    interface SysColumnRepo extends JpaRepository<SysColumn, String> {
        List<SysColumn> findByTable_NameAndTenantId(String tableName, String tenantId);
        List<SysColumn> findByTenantId(String tenantId);
        Optional<SysColumn> findByTable_NameAndNameAndTenantId(
                String tableName, String columnName, String tenantId);
        void deleteByTable_NameAndTenantId(String tableName, String tenantId);
    }

    interface SysRelationshipRepo extends JpaRepository<SysRelationship, String> {
        List<SysRelationship> findByParentTableAndTenantId(String parentTable, String tenantId);
        List<SysRelationship> findByChildTableAndTenantId(String childTable, String tenantId);
        List<SysRelationship> findByTenantId(String tenantId);
    }

    interface SysIndexRepo extends JpaRepository<SysIndex, String> {
        List<SysIndex> findByTableNameAndTenantId(String tableName, String tenantId);
        List<SysIndex> findByTenantId(String tenantId);
        void deleteByTableNameAndTenantId(String tableName, String tenantId);
    }
}
