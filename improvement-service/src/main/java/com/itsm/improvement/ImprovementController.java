package com.itsm.improvement;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.improvement.domain.Improvement; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/improvements") @TenantScoped
public class ImprovementController {
    private final EntityManager em;
    public ImprovementController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<Improvement>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT i FROM Improvement i WHERE i.tenantId=:t",Improvement.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<Improvement> create(@RequestBody Improvement imp) {
        imp.setTenantId(TenantContext.getRequired()); imp.calculateRoi(); em.persist(imp);
        return ResponseEntity.status(HttpStatus.CREATED).body(imp);
    }
}
