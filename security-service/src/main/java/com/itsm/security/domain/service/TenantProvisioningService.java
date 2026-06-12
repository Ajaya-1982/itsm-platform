package com.itsm.security.domain.service;

import com.itsm.security.domain.model.*;
import com.itsm.security.infrastructure.SecurityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Creates the initial security setup when a new tenant is provisioned.
 * <p>
 * Every tenant gets: a tenant-admin user, standard roles (admin, itil, user),
 * and base permissions.  The tenant admin can then create additional users
 * and roles within their tenant boundary.
 * </p>
 */
@Service
public class TenantProvisioningService {

    private static final Logger log = LoggerFactory.getLogger(TenantProvisioningService.class);

    private final SecurityRepository.UserRepo userRepo;
    private final SecurityRepository.RoleRepo roleRepo;
    private final SecurityRepository.PermissionRepo permissionRepo;
    private final PasswordEncoder passwordEncoder;

    public TenantProvisioningService(SecurityRepository.UserRepo userRepo,
                                      SecurityRepository.RoleRepo roleRepo,
                                      SecurityRepository.PermissionRepo permissionRepo,
                                      PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.roleRepo = roleRepo;
        this.permissionRepo = permissionRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User provisionTenantAdmin(String tenantId, String adminEmail, String adminPassword) {
        log.info("Provisioning security setup for tenant '{}'", tenantId);

        // Create base permissions
        Permission readIncident = permissionRepo.save(
                new Permission("READ:Incident", "Incident", "READ", tenantId));
        Permission writeIncident = permissionRepo.save(
                new Permission("WRITE:Incident", "Incident", "WRITE", tenantId));
        Permission readTask = permissionRepo.save(
                new Permission("READ:Task", "Task", "READ", tenantId));
        Permission writeTask = permissionRepo.save(
                new Permission("WRITE:Task", "WRITE", "READ", tenantId));

        // Create tenant admin role
        Role adminRole = new Role("TENANT_ADMIN", "Tenant Administrator", tenantId);
        adminRole.setPermissions(Set.of(readIncident, writeIncident, readTask, writeTask));
        adminRole = roleRepo.save(adminRole);

        // Create ITIL user role
        Role itilRole = new Role("itil", "ITIL User", tenantId);
        itilRole.setPermissions(Set.of(readIncident, readTask));
        itilRole = roleRepo.save(itilRole);

        // Create tenant admin user
        User admin = new User("admin", adminEmail,
                passwordEncoder.encode(adminPassword), tenantId);
        admin.setRoles(Set.of(adminRole));
        admin.setLocale("en");
        admin = userRepo.save(admin);

        log.info("Tenant '{}' provisioned: admin user '{}', {} roles, {} permissions",
                 tenantId, admin.getUsername(), 2, 4);
        return admin;
    }
}
