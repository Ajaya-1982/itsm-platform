package com.itsm.security.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.Role;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@TenantScoped
public class RoleController {

    private final SecurityRepository.RoleRepo roleRepo;

    public RoleController(SecurityRepository.RoleRepo roleRepo) {
        this.roleRepo = roleRepo;
    }

    @GetMapping
    public ResponseEntity<List<Role>> listRoles() {
        return ResponseEntity.ok(roleRepo.findAllByTenantId(TenantContext.getRequired()));
    }

    @PostMapping
    public ResponseEntity<Role> createRole(@RequestBody CreateRoleRequest req) {
        Role role = new Role(req.name(), req.description(), TenantContext.getRequired());
        return ResponseEntity.status(HttpStatus.CREATED).body(roleRepo.save(role));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable String id) {
        roleRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record CreateRoleRequest(String name, String description) {}
}
