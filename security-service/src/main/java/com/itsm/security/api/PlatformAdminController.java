package com.itsm.security.api;

import com.itsm.common.annotation.CrossTenant;
import com.itsm.security.domain.model.User;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Platform-admin operations — cross-tenant user and tenant management.
 */
@RestController
@RequestMapping("/api/admin")
@CrossTenant
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class PlatformAdminController {

    private final SecurityRepository.UserRepo userRepo;

    public PlatformAdminController(SecurityRepository.UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @GetMapping("/tenants/{tenantId}/users")
    public ResponseEntity<List<User>> listTenantUsers(@PathVariable String tenantId) {
        return ResponseEntity.ok(userRepo.findAllByTenantId(tenantId));
    }

    @GetMapping("/tenants/{tenantId}/users/{userId}")
    public ResponseEntity<User> getTenantUser(@PathVariable String tenantId,
                                               @PathVariable String userId) {
        return ResponseEntity.ok(userRepo.findById(userId)
                .orElseThrow(() -> new com.itsm.common.exception.RecordNotFoundException(
                        "User", userId)));
    }
}
