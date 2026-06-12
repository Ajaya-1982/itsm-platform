package com.itsm.risk;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.risk.domain.Risk; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/risks") @TenantScoped
public class RiskController {
    private final EntityManager em;
    public RiskController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<Risk>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT r FROM Risk r WHERE r.tenantId=:t",Risk.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<Risk> create(@RequestBody Risk r) {
        r.setTenantId(TenantContext.getRequired()); r.calculateRiskLevels(); em.persist(r);
        return ResponseEntity.status(HttpStatus.CREATED).body(r);
    }
}
