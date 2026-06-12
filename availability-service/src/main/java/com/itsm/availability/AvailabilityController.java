package com.itsm.availability;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.availability.domain.AvailabilityTarget; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/availability") @TenantScoped
public class AvailabilityController {
    private final EntityManager em;
    public AvailabilityController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<AvailabilityTarget>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT a FROM AvailabilityTarget a WHERE a.tenantId=:t",AvailabilityTarget.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<AvailabilityTarget> create(@RequestBody AvailabilityTarget t) {
        t.setTenantId(TenantContext.getRequired()); em.persist(t);
        return ResponseEntity.status(HttpStatus.CREATED).body(t);
    }
}
