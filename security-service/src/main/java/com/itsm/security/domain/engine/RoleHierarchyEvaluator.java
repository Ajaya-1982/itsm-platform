package com.itsm.security.domain.engine;

import com.itsm.security.domain.model.Permission;
import com.itsm.security.domain.model.Role;
import com.itsm.security.infrastructure.SecurityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Evaluates role hierarchies to determine effective permissions.
 * <p>
 * A role can contain other roles and inherit their permissions.
 * This evaluator flattens the hierarchy and collects all permissions
 * transitively.
 * </p>
 */
@Component
public class RoleHierarchyEvaluator {

    private static final Logger log = LoggerFactory.getLogger(RoleHierarchyEvaluator.class);

    private final SecurityRepository.RoleRepo roleRepo;

    public RoleHierarchyEvaluator(SecurityRepository.RoleRepo roleRepo) {
        this.roleRepo = roleRepo;
    }

    /**
     * Returns true if any of the given role names transitively contain
     * the required permission.
     */
    public boolean hasPermission(Set<String> roleNames, String requiredPermission) {
        for (String roleName : roleNames) {
            Set<String> effectivePermissions = getEffectivePermissions(roleName);
            if (effectivePermissions.contains(requiredPermission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns all permissions transitively granted by a role and its
     * contained roles.
     */
    public Set<String> getEffectivePermissions(String roleName) {
        Set<String> permissions = new HashSet<>();
        Set<String> visited = new HashSet<>();
        collectPermissions(roleName, permissions, visited);
        return permissions;
    }

    private void collectPermissions(String roleName, Set<String> permissions,
                                     Set<String> visited) {
        if (!visited.add(roleName)) return;

        Optional<Role> optRole = roleRepo.findByName(roleName);
        if (optRole.isEmpty()) return;

        Role role = optRole.get();

        // Direct permissions
        for (Permission p : role.getPermissions()) {
            permissions.add(p.getName());
        }

        // Contained roles (parent first for hierarchy traversal)
        if (role.getParentRole() != null) {
            collectPermissions(role.getParentRole().getName(), permissions, visited);
        }
        for (Role child : role.getContainedRoles()) {
            collectPermissions(child.getName(), permissions, visited);
        }
    }

    /**
     * Returns all contained role names (transitive closure).
     */
    public Set<String> getAllRoleNames(String roleName) {
        Set<String> names = new HashSet<>();
        Set<String> visited = new HashSet<>();
        collectRoleNames(roleName, names, visited);
        return names;
    }

    private void collectRoleNames(String roleName, Set<String> names, Set<String> visited) {
        if (!visited.add(roleName)) return;
        names.add(roleName);

        roleRepo.findByName(roleName).ifPresent(role -> {
            if (role.getParentRole() != null) {
                collectRoleNames(role.getParentRole().getName(), names, visited);
            }
            for (Role child : role.getContainedRoles()) {
                collectRoleNames(child.getName(), names, visited);
            }
        });
    }
}
