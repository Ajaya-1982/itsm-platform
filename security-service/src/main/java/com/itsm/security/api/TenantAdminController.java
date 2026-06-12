package com.itsm.security.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.User;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Tenant-admin operations — manage users and groups within the tenant boundary.
 */
@RestController
@RequestMapping("/api/tenant-admin")
@TenantScoped
@PreAuthorize("hasRole('TENANT_ADMIN')")
public class TenantAdminController {

    private final SecurityRepository.UserRepo userRepo;

    public TenantAdminController(SecurityRepository.UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> manageUsers() {
        return ResponseEntity.ok(userRepo.findAllByTenantId(TenantContext.getRequired()));
    }

    @PutMapping("/users/{id}/roles")
    public ResponseEntity<User> updateUserRoles(@PathVariable String id,
                                                  @RequestBody java.util.Set<String> roleIds) {
        User user = userRepo.findById(id)
                .orElseThrow(() -> new com.itsm.common.exception.RecordNotFoundException("User", id));
        // Role assignment delegated to RoleService
        return ResponseEntity.ok(userRepo.save(user));
    }
}
