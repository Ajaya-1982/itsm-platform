package com.itsm.approval.infrastructure;

import com.itsm.approval.domain.model.ApprovalRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ApprovalNotificationService {

    private static final Logger log = LoggerFactory.getLogger(ApprovalNotificationService.class);

    public void notifyApprovers(ApprovalRequest request) {
        log.info("Notifying approvers for request {} [tenant={}, level={}]",
                request.getSysId(), request.getTenantId(), request.getCurrentLevel());
        // Production: calls notification-service with tenant context
    }

    public void notifyApproved(ApprovalRequest request) {
        log.info("Approval {} APPROVED — notifying requester [tenant={}]",
                request.getSysId(), request.getTenantId());
    }

    public void notifyRejected(ApprovalRequest request, String reason) {
        log.info("Approval {} REJECTED: {} — notifying requester [tenant={}]",
                request.getSysId(), reason, request.getTenantId());
    }

    public void notifyEscalated(ApprovalRequest request, int newLevel) {
        log.info("Approval {} escalated to level {} [tenant={}]",
                request.getSysId(), newLevel, request.getTenantId());
    }
}
