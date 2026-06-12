package com.itsm.portfolio;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.portfolio.domain.PortfolioEntry; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/portfolio") @TenantScoped
public class PortfolioController {
    private final EntityManager em;
    public PortfolioController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<PortfolioEntry>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT p FROM PortfolioEntry p WHERE p.tenantId=:t",PortfolioEntry.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<PortfolioEntry> create(@RequestBody PortfolioEntry e) {
        e.setTenantId(TenantContext.getRequired()); em.persist(e);
        return ResponseEntity.status(HttpStatus.CREATED).body(e);
    }
}
