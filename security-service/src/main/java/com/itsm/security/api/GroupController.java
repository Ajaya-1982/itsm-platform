package com.itsm.security.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.Group;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
@TenantScoped
public class GroupController {

    private final SecurityRepository.GroupRepo groupRepo;

    public GroupController(SecurityRepository.GroupRepo groupRepo) {
        this.groupRepo = groupRepo;
    }

    @GetMapping
    public ResponseEntity<List<Group>> listGroups() {
        return ResponseEntity.ok(groupRepo.findAllByTenantId(TenantContext.getRequired()));
    }

    @PostMapping
    public ResponseEntity<Group> createGroup(@RequestBody CreateGroupRequest req) {
        Group group = new Group(req.name(), req.description(), TenantContext.getRequired());
        group.setType(req.type());
        return ResponseEntity.status(HttpStatus.CREATED).body(groupRepo.save(group));
    }

    public record CreateGroupRequest(String name, String description, String type) {}
}
