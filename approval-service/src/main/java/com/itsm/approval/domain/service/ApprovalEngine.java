package com.itsm.approval.domain.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itsm.approval.domain.model.*;
import com.itsm.common.tenant.TenantContext;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
public class ApprovalEngine {

    private static final Logger log = LoggerFactory.getLogger(ApprovalEngine.class);
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();
    private final EntityManager em;
    private final ObjectMapper mapper = new ObjectMapper();

    public ApprovalEngine(EntityManager em) { this.em = em; }

    @Transactional
    public ApprovalRequest startApproval(String definitionName, String recordId,
                                          String tableName) {
        String tenantId = TenantContext.getRequired();
        ApprovalDefinition def = em.createQuery(
                "SELECT d FROM ApprovalDefinition d WHERE d.name = :name "
                + "AND d.tenantId = :tenant AND d.isActive = true",
                ApprovalDefinition.class)
                .setParameter("name", definitionName).setParameter("tenant", tenantId)
                .getSingleResult();

        ApprovalRequest request = new ApprovalRequest(
                def.getSysId(), recordId, tableName, tenantId);
        em.persist(request);

        // Notify approvers for the first level
        notifyApprovers(def, request);

        log.info("Approval '{}' started for {}.{} [tenant={}]",
                definitionName, tableName, recordId, tenantId);
        return request;
    }

    @Transactional
    public ApprovalRequest approve(String requestId, String approverId,
                                    String approverName, String comments) {
        ApprovalRequest request = getPendingRequest(requestId);
        ApprovalDefinition def = em.find(ApprovalDefinition.class, request.getDefinitionId());

        Approval approval = Approval.approved(approverId, approverName, comments,
                request.getCurrentLevel());
        addApproval(request, approval);

        if (isFullyApproved(request, def)) {
            request.setStatus(ApprovalRequest.APPROVED);
            request.setCompletedAt(Instant.now());
            notifyRequester(request, true);
            log.info("Approval request {} fully APPROVED", requestId);
        }
        return em.merge(request);
    }

    @Transactional
    public ApprovalRequest reject(String requestId, String approverId,
                                   String approverName, String reason) {
        ApprovalRequest request = getPendingRequest(requestId);

        Approval approval = Approval.rejected(approverId, approverName, reason,
                request.getCurrentLevel());
        addApproval(request, approval);

        request.setStatus(ApprovalRequest.REJECTED);
        request.setCompletedAt(Instant.now());
        notifyRequester(request, false);
        log.info("Approval request {} REJECTED by {}", requestId, approverId);

        return em.merge(request);
    }

    @Transactional
    public ApprovalRequest escalate(String requestId) {
        ApprovalRequest request = getPendingRequest(requestId);
        ApprovalDefinition def = em.find(ApprovalDefinition.class, request.getDefinitionId());
        request.setCurrentLevel(request.getCurrentLevel() + 1);
        notifyApprovers(def, request);
        log.info("Approval request {} escalated to level {}", requestId, request.getCurrentLevel());
        return em.merge(request);
    }

    public ApprovalRequest getStatus(String requestId) {
        return em.find(ApprovalRequest.class, requestId);
    }

    // ── Strategy check ──────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private boolean isFullyApproved(ApprovalRequest request, ApprovalDefinition def) {
        long currentLevelApprovals = 0;
        try {
            List<Map<String, Object>> approvals = new ArrayList<>();
            if (request.getApprovals() != null) {
                approvals = mapper.readValue(request.getApprovals(),
                        new TypeReference<List<Map<String, Object>>>() {});
            }

            currentLevelApprovals = approvals.stream()
                    .filter(a -> String.valueOf(a.get("level"))
                            .equals(String.valueOf(request.getCurrentLevel())))
                    .filter(a -> "APPROVED".equals(a.get("decision")))
                    .count();

            // Parse level configuration from definition's levels JSON
            List<Map<String, Object>> levels = mapper.readValue(def.getLevels(),
                    new TypeReference<List<Map<String, Object>>>() {});
            if (request.getCurrentLevel() <= 0
                    || request.getCurrentLevel() > levels.size()) {
                return true; // No more levels → fully approved
            }

            Map<String, Object> currentLevel = levels.get(request.getCurrentLevel() - 1);
            int requiredApprovers = ((Number) currentLevel.getOrDefault(
                    "requiredApprovers", 1)).intValue();
            String strategy = def.getStrategy();

            boolean levelComplete = switch (strategy) {
                case ApprovalDefinition.ANY -> currentLevelApprovals >= 1;
                case ApprovalDefinition.ALL -> currentLevelApprovals >= requiredApprovers;
                case ApprovalDefinition.MAJORITY -> currentLevelApprovals > requiredApprovers / 2;
                case ApprovalDefinition.FIRST_RESPONSE -> approvals.stream()
                        .anyMatch(a -> String.valueOf(a.get("level"))
                                .equals(String.valueOf(request.getCurrentLevel()))
                                && !"ABSTAINED".equals(a.get("decision")));
                default -> currentLevelApprovals >= requiredApprovers;
            };

            if (levelComplete && request.getCurrentLevel() >= levels.size()) {
                return true; // All levels complete
            }
            if (levelComplete) {
                request.setCurrentLevel(request.getCurrentLevel() + 1);
                ApprovalDefinition freshDef = em.find(ApprovalDefinition.class,
                        request.getDefinitionId());
                notifyApprovers(freshDef, request);
            }
            return false;
        } catch (Exception e) {
            log.error("Error checking approval completeness: {}", e.getMessage());
            return currentLevelApprovals >= 1; // Safe fallback: 1 approval = done
        }
    }

    // ── Cross-service notification calls ─────────────────────────

    private void notifyApprovers(ApprovalDefinition def, ApprovalRequest request) {
        try {
            Map<String, Object> body = Map.of(
                    "definitionName", "approval_requested",
                    "channel", "EMAIL",
                    "recordData", Map.of(
                            "tableName", request.getTableName(),
                            "recordId", request.getRecordId(),
                            "approvalRequestId", request.getSysId(),
                            "level", String.valueOf(request.getCurrentLevel())
                    ),
                    "branding", Map.of()
            );
            String url = "http://localhost:8087/api/notifications/send";
            post(url, body, request.getTenantId());
            log.debug("Approvers notified for request {}, level {}",
                    request.getSysId(), request.getCurrentLevel());
        } catch (Exception e) {
            log.warn("Failed to notify approvers (non-fatal): {}", e.getMessage());
        }
    }

    private void notifyRequester(ApprovalRequest request, boolean approved) {
        try {
            Map<String, Object> body = Map.of(
                    "definitionName", approved ? "approval_approved" : "approval_rejected",
                    "channel", "EMAIL",
                    "recordData", Map.of(
                            "tableName", request.getTableName(),
                            "recordId", request.getRecordId(),
                            "status", approved ? "APPROVED" : "REJECTED"
                    ),
                    "branding", Map.of()
            );
            String url = "http://localhost:8087/api/notifications/send";
            post(url, body, request.getTenantId());
        } catch (Exception e) {
            log.warn("Failed to notify requester (non-fatal): {}", e.getMessage());
        }
    }

    private void post(String url, Object body, String tenantId) throws Exception {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("X-Tenant-Id", tenantId)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .timeout(Duration.ofSeconds(10))
                .build();
        HTTP.send(req, HttpResponse.BodyHandlers.ofString());
    }

    // ── Helpers ──────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void addApproval(ApprovalRequest request, Approval approval) {
        try {
            List<Map<String, Object>> approvals = new ArrayList<>();
            if (request.getApprovals() != null) {
                approvals = mapper.readValue(request.getApprovals(),
                        new TypeReference<List<Map<String, Object>>>() {});
            }
            approvals.add(Map.of(
                    "approverId", approval.approverId(),
                    "approverName", approval.approverName(),
                    "decision", approval.decision(),
                    "comments", approval.comments(),
                    "level", approval.level(),
                    "timestamp", approval.timestamp().toString()
            ));
            request.setApprovals(mapper.writeValueAsString(approvals));
        } catch (Exception e) {
            log.error("Failed to serialize approval: {}", e.getMessage());
        }
    }

    private ApprovalRequest getPendingRequest(String requestId) {
        ApprovalRequest request = em.find(ApprovalRequest.class, requestId);
        if (request == null || !ApprovalRequest.PENDING.equals(request.getStatus())) {
            throw new IllegalStateException("Cannot action request in status: "
                    + (request != null ? request.getStatus() : "null"));
        }
        return request;
    }
}
