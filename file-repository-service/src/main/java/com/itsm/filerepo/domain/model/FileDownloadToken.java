package com.itsm.filerepo.domain.model;

import java.time.Instant;
import java.util.UUID;

public record FileDownloadToken(
        String token,
        String fileId,
        String tenantId,
        Instant expiryTime,
        int maxDownloads,
        int downloadCount
) {
    public static FileDownloadToken create(String fileId, String tenantId,
                                            Instant expiry, int maxDownloads) {
        return new FileDownloadToken(UUID.randomUUID().toString().substring(0, 12),
                fileId, tenantId, expiry, maxDownloads, 0);
    }

    public boolean isExpired() { return Instant.now().isAfter(expiryTime); }
    public boolean isExhausted() { return downloadCount >= maxDownloads; }
    public boolean isValid() { return !isExpired() && !isExhausted(); }
}
