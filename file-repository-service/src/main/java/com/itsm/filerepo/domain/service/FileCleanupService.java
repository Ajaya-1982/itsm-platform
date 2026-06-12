package com.itsm.filerepo.domain.service;

import com.itsm.filerepo.infrastructure.FileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class FileCleanupService {

    private static final Logger log = LoggerFactory.getLogger(FileCleanupService.class);
    private final FileRepository fileRepo;

    public FileCleanupService(FileRepository fileRepo) { this.fileRepo = fileRepo; }

    @Scheduled(cron = "${file.cleanup.expired.cron:0 0 3 * * ?}")
    public void purgeExpiredFiles() {
        int count = fileRepo.deleteExpiredFiles();
        log.info("Purged {} expired files", count);
    }

    @Scheduled(cron = "${file.cleanup.orphaned.cron:0 30 3 * * ?}")
    public void purgeOrphanedFiles() {
        int count = fileRepo.deleteOrphanedFiles();
        log.info("Purged {} orphaned files", count);
    }

    public void archiveByPolicy(int retentionDays) {
        log.info("Archiving files older than {} days", retentionDays);
    }
}
