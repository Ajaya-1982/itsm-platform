package com.itsm.servicecatalog;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.servicecatalog.domain.Service; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/catalog") @TenantScoped
public class CatalogController {
    private final EntityManager em;
    public CatalogController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<Service>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT s FROM Service s WHERE s.tenantId=:t",Service.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<Service> create(@RequestBody Service svc) {
        svc.setTenantId(TenantContext.getRequired()); em.persist(svc);
        return ResponseEntity.status(HttpStatus.CREATED).body(svc);
    }
}
