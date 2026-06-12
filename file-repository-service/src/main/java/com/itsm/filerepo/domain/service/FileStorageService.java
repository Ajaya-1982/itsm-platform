package com.itsm.filerepo.domain.service;

import com.itsm.common.tenant.TenantContext;
import com.itsm.filerepo.domain.model.*;
import com.itsm.filerepo.infrastructure.FileRepository;
import com.itsm.filerepo.infrastructure.storage.StorageBackend;
import com.itsm.filerepo.infrastructure.storage.StorageRouter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@Service
public class FileStorageService {

    private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
    private final FileRepository fileRepo;
    private final StorageRouter storageRouter;

    public FileStorageService(FileRepository fileRepo, StorageRouter storageRouter) {
        this.fileRepo = fileRepo;
        this.storageRouter = storageRouter;
    }

    @Transactional
    public FileRecord upload(InputStream stream, String originalFileName,
                              String mimeType, long fileSize) {
        String tenantId = TenantContext.getRequired();
        String checksum = computeSha256(stream);
        String fileName = UUID.randomUUID().toString() + "_" + sanitize(originalFileName);

        StorageBackend backend = storageRouter.selectBackend(tenantId);
        String storagePath = tenantId + "/" + java.time.LocalDate.now() + "/" + fileName;

        String storedPath = backend.store(stream, storagePath, Map.of("mimeType", mimeType));

        FileRecord record = new FileRecord(fileName, originalFileName, mimeType,
                fileSize, storedPath, storageRouter.getBackendName(tenantId),
                checksum, tenantId);
        fileRepo.save(record);
        log.info("File uploaded: {} ({} bytes) [tenant={}]", originalFileName, fileSize, tenantId);
        return record;
    }

    public FileRecord getFile(String fileId) {
        return fileRepo.findByIdAndTenantId(fileId, TenantContext.getRequired())
                .orElseThrow(() -> new com.itsm.common.exception.RecordNotFoundException("File", fileId));
    }

    public InputStream download(String fileId) {
        FileRecord record = getFile(fileId);
        StorageBackend backend = storageRouter.getBackend(record.getStorageBackend());
        return backend.retrieve(record.getStoragePath());
    }

    @Transactional
    public void delete(String fileId) {
        FileRecord record = getFile(fileId);
        record.setStatus(FileRecord.STATUS_DELETED);
        fileRepo.update(record);
        log.info("File soft-deleted: {} [tenant={}]", fileId, record.getTenantId());
    }

    public List<FileVersion> getVersions(String fileId) {
        return fileRepo.findVersionsByFileId(fileId);
    }

    @Transactional
    public FileVersion createVersion(String fileId, InputStream stream,
                                      String fileName, long fileSize, String changeNote) {
        FileRecord record = getFile(fileId);
        int newVersion = record.getVersion() + 1;
        String storagePath = record.getTenantId() + "/versions/" + record.getFileName()
                + "/v" + newVersion;

        StorageBackend backend = storageRouter.getBackend(record.getStorageBackend());
        backend.store(stream, storagePath, Map.of());

        FileVersion version = new FileVersion(record, newVersion, fileName,
                fileSize, storagePath, record.getTenantId());
        version.setChangeNote(changeNote);
        fileRepo.saveVersion(version);
        record.setVersion(newVersion);
        fileRepo.update(record);
        return version;
    }

    public FileDownloadToken generateDownloadToken(String fileId, Instant expiry) {
        FileRecord record = getFile(fileId);
        return FileDownloadToken.create(fileId, record.getTenantId(), expiry, 5);
    }

    public FileRecord validateDownloadToken(String token) {
        return fileRepo.findByDownloadToken(token)
                .filter(t -> t.isValid())
                .map(t -> getFile(t.fileId()))
                .orElseThrow(() -> new com.itsm.common.exception.SecurityException("Invalid or expired token"));
    }

    private String computeSha256(InputStream stream) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            int read;
            while ((read = stream.read(buf)) != -1) md.update(buf, 0, read);
            StringBuilder hex = new StringBuilder();
            for (byte b : md.digest()) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (Exception e) {
            return "unknown";
        }
    }

    private String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
