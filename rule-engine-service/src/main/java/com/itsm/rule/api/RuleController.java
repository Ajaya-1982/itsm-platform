package com.itsm.rule.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.rule.domain.dsl.RuleParser;
import com.itsm.rule.domain.engine.RuleExecutor;
import com.itsm.rule.domain.engine.RuleRegistry;
import com.itsm.rule.domain.model.Rule;
import com.itsm.rule.infrastructure.RuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rules")
@TenantScoped
public class RuleController {

    private final RuleRepository repository;
    private final RuleExecutor executor;
    private final RuleRegistry registry;
    private final RuleParser parser;

    public RuleController(RuleRepository repository, RuleExecutor executor,
                           RuleRegistry registry, RuleParser parser) {
        this.repository = repository;
        this.executor = executor;
        this.registry = registry;
        this.parser = parser;
    }

    @GetMapping
    public ResponseEntity<List<Rule>> listRules() {
        return ResponseEntity.ok(repository.findAllByTenantId(TenantContext.getRequired()));
    }

    @PostMapping
    public ResponseEntity<Rule> createRule(@RequestBody Rule rule) {
        rule.setTenantId(TenantContext.getRequired());
        Rule saved = repository.save(rule);
        registry.invalidate(rule.getTenantId(), rule.getTableName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rule> updateRule(@PathVariable String id, @RequestBody Rule updated) {
        updated.setSysId(id);
        updated.setTenantId(TenantContext.getRequired());
        Rule saved = repository.update(updated);
        registry.invalidate(saved.getTenantId(), saved.getTableName());
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable String id) {
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/parse")
    public ResponseEntity<List<Rule>> parseDsl(@RequestBody String dslText) {
        return ResponseEntity.ok(parser.parse(dslText));
    }

    @PostMapping("/test")
    public ResponseEntity<?> testRule(@RequestBody TestRuleRequest request) {
        Map<String, Object> result = executor.executeRules(
                request.tableName(), request.triggerType(),
                request.current(), request.previous() != null
                        ? request.previous() : Map.of());
        return ResponseEntity.ok(Map.of(
                "result", result,
                "modified", !result.equals(request.current())
        ));
    }

    public record TestRuleRequest(String tableName, String triggerType,
                                   Map<String, Object> current,
                                   Map<String, Object> previous) {}
}
