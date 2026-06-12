package com.itsm.approval.domain.model;

import java.time.Instant;

/**
 * A single approval decision record — serialised as JSON within
 * ApprovalRequest.approvals.
 */
public record Approval(
        String approverId,
        String approverName,
        String decision,    // APPROVED, REJECTED, ABSTAINED
        String comments,
        int level,
        Instant timestamp
) {
    public static Approval approved(String approverId, String name,
                                     String comments, int level) {
        return new Approval(approverId, name, "APPROVED", comments, level, Instant.now());
    }

    public static Approval rejected(String approverId, String name,
                                     String reason, int level) {
        return new Approval(approverId, name, "REJECTED", reason, level, Instant.now());
    }

    public boolean isApproved() { return "APPROVED".equals(decision); }
    public boolean isRejected() { return "REJECTED".equals(decision); }
}
