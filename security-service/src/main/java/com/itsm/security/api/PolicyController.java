package com.itsm.security.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.Policy;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/policies")
@TenantScoped
public class PolicyController {

    private final SecurityRepository.PolicyRepo policyRepo;

    public PolicyController(SecurityRepository.PolicyRepo policyRepo) {
        this.policyRepo = policyRepo;
    }

    @GetMapping
    public ResponseEntity<List<Policy>> listPolicies() {
        return ResponseEntity.ok(policyRepo.findAllByTenantId(TenantContext.getRequired()));
    }

    @PostMapping
    public ResponseEntity<Policy> createPolicy(@RequestBody CreatePolicyRequest req) {
        Policy policy = new Policy(req.name(), req.effect(),
                req.conditionExpression(), TenantContext.getRequired());
        policy.setTargetTable(req.targetTable());
        policy.setTargetOperation(req.targetOperation());
        policy.setPriority(req.priority());
        return ResponseEntity.status(HttpStatus.CREATED).body(policyRepo.save(policy));
    }

    @PostMapping("/{id}/test")
    public ResponseEntity<?> testPolicy(@PathVariable String id,
                                         @RequestBody java.util.Map<String, Object> context) {
        // Test a policy against a provided context without persisting
        return ResponseEntity.ok(Map.of("result", "not_evaluated"));
    }

    public record CreatePolicyRequest(String name, String effect,
                                       String conditionExpression,
                                       String targetTable, String targetOperation,
                                       int priority) {}
}
