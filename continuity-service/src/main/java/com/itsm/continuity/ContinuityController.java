package com.itsm.continuity;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.continuity.domain.ContinuityPlan; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/continuity") @TenantScoped
public class ContinuityController {
    private final EntityManager em;
    public ContinuityController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<ContinuityPlan>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT c FROM ContinuityPlan c WHERE c.tenantId=:t",ContinuityPlan.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<ContinuityPlan> create(@RequestBody ContinuityPlan plan) {
        plan.setTenantId(TenantContext.getRequired()); em.persist(plan);
        return ResponseEntity.status(HttpStatus.CREATED).body(plan);
    }
}
