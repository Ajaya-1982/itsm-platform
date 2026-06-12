package com.itsm.security.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.Permission;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@TenantScoped
public class PermissionController {

    private final SecurityRepository.PermissionRepo permissionRepo;

    public PermissionController(SecurityRepository.PermissionRepo permissionRepo) {
        this.permissionRepo = permissionRepo;
    }

    @GetMapping
    public ResponseEntity<List<Permission>> listPermissions() {
        return ResponseEntity.ok(permissionRepo.findAllByTenantId(TenantContext.getRequired()));
    }
}
