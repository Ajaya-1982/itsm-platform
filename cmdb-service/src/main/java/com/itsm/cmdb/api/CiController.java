package com.itsm.cmdb.api;

import com.itsm.cmdb.domain.model.*;
import com.itsm.cmdb.domain.service.*;
import com.itsm.common.annotation.TenantScoped;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/cmdb")
@TenantScoped
public class CiController {

    private final CiService ciService;
    private final CiRelationService relationService;
    private final BaselineService baselineService;

    public CiController(CiService ciService, CiRelationService relationService,
                         BaselineService baselineService) {
        this.ciService = ciService;
        this.relationService = relationService;
        this.baselineService = baselineService;
    }

    @GetMapping
    public ResponseEntity<List<ConfigurationItem>> listCis(
            @RequestParam(required = false) String type) {
        return ResponseEntity.ok(type != null ? ciService.listByType(type) : ciService.listAll());
    }

    @GetMapping("/{ciId}")
    public ResponseEntity<ConfigurationItem> getCi(@PathVariable String ciId) {
        return ciService.get(ciId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ConfigurationItem> createCi(@RequestBody ConfigurationItem ci) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ciService.create(ci));
    }

    @DeleteMapping("/{ciId}")
    public ResponseEntity<Void> deleteCi(@PathVariable String ciId) {
        ciService.delete(ciId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/relations")
    public ResponseEntity<CiRelation> createRelation(@RequestBody CiRelation relation) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(relationService.createRelation(relation));
    }

    @GetMapping("/{ciId}/relations")
    public ResponseEntity<List<CiRelation>> getRelations(@PathVariable String ciId) {
        return ResponseEntity.ok(relationService.getRelations(ciId));
    }

    @GetMapping("/path")
    public ResponseEntity<DependencyPath> findPath(@RequestParam String from,
                                                     @RequestParam String to) {
        return ResponseEntity.ok(relationService.findPath(from, to));
    }

    @GetMapping("/{ciId}/impact")
    public ResponseEntity<Set<String>> impactAnalysis(@PathVariable String ciId) {
        return ResponseEntity.ok(relationService.impactAnalysis(ciId));
    }

    @PostMapping("/baselines")
    public ResponseEntity<CiBaseline> createBaseline(@RequestParam String name) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(baselineService.createBaseline(name));
    }

    @PostMapping("/baselines/compare")
    public ResponseEntity<?> compareBaselines(@RequestParam String b1, @RequestParam String b2) {
        return ResponseEntity.ok(baselineService.compareBaselines(b1, b2));
    }
}
