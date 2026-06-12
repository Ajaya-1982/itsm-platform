package com.itsm.governance;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.governance.domain.Policy; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/governance") @TenantScoped
public class GovernanceController {
    private final EntityManager em;
    public GovernanceController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<Policy>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT p FROM Policy p WHERE p.tenantId=:t",Policy.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<Policy> create(@RequestBody Policy p) {
        p.setTenantId(TenantContext.getRequired()); em.persist(p);
        return ResponseEntity.status(HttpStatus.CREATED).body(p);
    }
}
