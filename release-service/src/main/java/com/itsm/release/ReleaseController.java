package com.itsm.release;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.release.domain.Release; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/releases") @TenantScoped
public class ReleaseController {
    private final EntityManager em;
    public ReleaseController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<Release>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT r FROM Release r WHERE r.tenantId=:t",Release.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<Release> create(@RequestBody Release r) {
        r.setTenantId(TenantContext.getRequired()); em.persist(r);
        return ResponseEntity.status(HttpStatus.CREATED).body(r);
    }
    @PutMapping("/{id}/status") public ResponseEntity<Release> updateStatus(@PathVariable String id, @RequestBody Map<String,String> body) {
        Release r = em.find(Release.class, id); if(r!=null) { r.setStatus(body.get("status")); em.merge(r); }
        return ResponseEntity.ok(r);
    }
}
