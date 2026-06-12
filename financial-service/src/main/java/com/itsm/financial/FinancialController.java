package com.itsm.financial;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.financial.domain.Budget; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/financial") @TenantScoped
public class FinancialController {
    private final EntityManager em;
    public FinancialController(EntityManager em) { this.em=em; }
    @GetMapping("/budgets") public ResponseEntity<List<Budget>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT b FROM Budget b WHERE b.tenantId=:t",Budget.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping("/budgets") public ResponseEntity<Budget> create(@RequestBody Budget b) {
        b.setTenantId(TenantContext.getRequired()); em.persist(b);
        return ResponseEntity.status(HttpStatus.CREATED).body(b);
    }
}
