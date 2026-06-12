package com.itsm.supplier;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.supplier.domain.Supplier; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/suppliers") @TenantScoped
public class SupplierController {
    private final EntityManager em;
    public SupplierController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<Supplier>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT s FROM Supplier s WHERE s.tenantId=:t",Supplier.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<Supplier> create(@RequestBody Supplier s) {
        s.setTenantId(TenantContext.getRequired()); em.persist(s);
        return ResponseEntity.status(HttpStatus.CREATED).body(s);
    }
}
