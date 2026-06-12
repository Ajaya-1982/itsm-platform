package com.itsm.knowledge;
import com.itsm.common.annotation.TenantScoped; import com.itsm.common.tenant.TenantContext;
import com.itsm.knowledge.domain.KnowledgeArticle; import jakarta.persistence.EntityManager;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/knowledge") @TenantScoped
public class KnowledgeController {
    private final EntityManager em;
    public KnowledgeController(EntityManager em) { this.em=em; }
    @GetMapping public ResponseEntity<List<KnowledgeArticle>> list() {
        return ResponseEntity.ok(em.createQuery("SELECT a FROM KnowledgeArticle a WHERE a.tenantId=:t",KnowledgeArticle.class)
                .setParameter("t",TenantContext.getRequired()).getResultList());
    }
    @PostMapping public ResponseEntity<KnowledgeArticle> create(@RequestBody KnowledgeArticle a) {
        a.setTenantId(TenantContext.getRequired()); em.persist(a);
        return ResponseEntity.status(HttpStatus.CREATED).body(a);
    }
    @PostMapping("/{id}/feedback") public ResponseEntity<?> feedback(@PathVariable String id, @RequestBody Map<String,String> body) {
        KnowledgeArticle a = em.find(KnowledgeArticle.class, id);
        if(a!=null && "helpful".equals(body.get("type"))) { a.setHelpfulCount(a.getHelpfulCount()+1); em.merge(a); }
        return ResponseEntity.ok(Map.of("status","RECORDED"));
    }
}
