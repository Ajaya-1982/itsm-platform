package com.itsm.security.infrastructure;

import com.itsm.security.domain.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface SecurityRepository {

    interface UserRepo extends JpaRepository<User, String> {
        Optional<User> findByUsernameAndTenantId(String username, String tenantId);
        Optional<User> findByEmailAndTenantId(String email, String tenantId);
        List<User> findAllByTenantId(String tenantId);
        boolean existsByUsernameAndTenantId(String username, String tenantId);
    }

    interface RoleRepo extends JpaRepository<Role, String> {
        Optional<Role> findByName(String name);
        Optional<Role> findByNameAndTenantId(String name, String tenantId);
        List<Role> findAllByTenantId(String tenantId);
        Set<Role> findByNameIn(Set<String> names);
    }

    interface PermissionRepo extends JpaRepository<Permission, String> {
        Optional<Permission> findByName(String name);
        List<Permission> findByResourceTypeAndOperation(String resourceType, String operation);
        List<Permission> findAllByTenantId(String tenantId);
    }

    interface GroupRepo extends JpaRepository<Group, String> {
        Optional<Group> findByNameAndTenantId(String name, String tenantId);
        List<Group> findAllByTenantId(String tenantId);
    }

    interface PolicyRepo extends JpaRepository<Policy, String> {
        List<Policy> findByEffectAndIsActiveTrueOrderByPriority(String effect);
        List<Policy> findByTargetTableAndIsActiveTrue(String targetTable);
        List<Policy> findAllByTenantId(String tenantId);
    }

    interface AclRepo extends JpaRepository<Acl, String> {
        Optional<Acl> findByResourceTypeAndResourceIdAndTenantId(
                String resourceType, String resourceId, String tenantId);
    }

    interface AceRepo extends JpaRepository<Ace, String> {
        List<Ace> findByAclAndPrincipalTypeAndPrincipalId(
                Acl acl, String principalType, String principalId);
    }

    interface RowLevelFilterRepo extends JpaRepository<RowLevelFilter, String> {
        List<RowLevelFilter> findByTargetTableAndOperationAndIsActiveTrueAndTenantId(
                String targetTable, String operation, String tenantId);
        List<RowLevelFilter> findAllByTenantId(String tenantId);
    }

    interface TenantAccessPolicyRepo extends JpaRepository<TenantAccessPolicy, String> {
        List<TenantAccessPolicy> findByUserIdAndIsActiveTrue(String userId);
        List<TenantAccessPolicy> findByTargetTenantIdAndIsActiveTrue(String targetTenantId);
    }
}
