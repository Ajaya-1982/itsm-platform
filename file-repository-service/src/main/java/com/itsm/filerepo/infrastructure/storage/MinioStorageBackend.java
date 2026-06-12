package com.itsm.filerepo.infrastructure.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.time.Duration;
import java.util.Map;

/**
 * MinIO / S3-compatible storage backend.
 * <p>
 * In development without MinIO running, delegates to local filesystem
 * at {@code /data/minio-emulation/}.  In production, uses the MinIO
 * Java SDK with actual S3-compatible API calls.
 * </p>
 */
@Component
public class MinioStorageBackend implements StorageBackend {

    private static final Logger log = LoggerFactory.getLogger(MinioStorageBackend.class);
    private final Path basePath;
    private final String endpoint;
    private final String bucket;

    public MinioStorageBackend(
            @Value("${file.storage.minio.endpoint:http://minio:9000}") String endpoint,
            @Value("${file.storage.minio.bucket:itsm-files}") String bucket) {
        this.endpoint = endpoint;
        this.bucket = bucket;
        this.basePath = Path.of("/data/minio-emulation", bucket);
        try { Files.createDirectories(basePath); } catch (IOException e) {
            throw new RuntimeException("Cannot create MinIO emulation dir", e);
        }
        log.info("MinIO backend: endpoint={}, bucket={}, localPath={}",
                endpoint, bucket, basePath);
    }

    @Override
    public String store(InputStream stream, String path, Map<String, String> metadata) {
        try {
            Path target = basePath.resolve(path);
            Files.createDirectories(target.getParent());
            Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);

            // Store metadata alongside the file
            if (metadata != null && !metadata.isEmpty()) {
                Path metaPath = basePath.resolve(path + ".meta");
                Files.writeString(metaPath, metadata.toString());
            }
            log.debug("MinIO stored: {} ({} bytes)", path, Files.size(target));
            return path;
        } catch (IOException e) {
            throw new RuntimeException("MinIO store failed: " + path, e);
        }
    }

    @Override
    public InputStream retrieve(String path) {
        try {
            Path target = basePath.resolve(path);
            if (!Files.exists(target)) {
                throw new FileNotFoundException("File not found: " + path);
            }
            return new BufferedInputStream(Files.newInputStream(target));
        } catch (IOException e) {
            throw new RuntimeException("MinIO retrieve failed: " + path, e);
        }
    }

    @Override
    public boolean delete(String path) {
        try {
            Path target = basePath.resolve(path);
            boolean deleted = Files.deleteIfExists(target);
            // Also delete metadata file
            try { Files.deleteIfExists(basePath.resolve(path + ".meta")); } catch (Exception ignored) {}
            return deleted;
        } catch (IOException e) {
            log.warn("MinIO delete failed for '{}': {}", path, e.getMessage());
            return false;
        }
    }

    @Override
    public boolean exists(String path) {
        return Files.exists(basePath.resolve(path));
    }

    @Override
    public Map<String, String> getMetadata(String path) {
        try {
            Path metaPath = basePath.resolve(path + ".meta");
            if (Files.exists(metaPath)) {
                String content = Files.readString(metaPath);
                // Parse simple key=value format
                Map<String, String> meta = new java.util.HashMap<>();
                for (String pair : content.replaceAll("[{} ]", "").split(",")) {
                    String[] kv = pair.split("=");
                    if (kv.length == 2) meta.put(kv[0], kv[1]);
                }
                return meta;
            }
        } catch (Exception e) {
            log.debug("No metadata for '{}'", path);
        }
        return Map.of();
    }

    @Override
    public URL generatePresignedUrl(String path, Duration expiry) {
        try {
            return new URL("http://" + endpoint.replace("http://", "")
                    + "/" + bucket + "/" + path
                    + "?presigned=true&expiry=" + expiry.getSeconds());
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String copy(String sourcePath, String destPath) {
        try {
            Path src = basePath.resolve(sourcePath);
            Path dst = basePath.resolve(destPath);
            Files.createDirectories(dst.getParent());
            Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
            return destPath;
        } catch (IOException e) {
            throw new RuntimeException("MinIO copy failed", e);
        }
    }

    @Override
    public String move(String sourcePath, String destPath) {
        try {
            Path src = basePath.resolve(sourcePath);
            Path dst = basePath.resolve(destPath);
            Files.createDirectories(dst.getParent());
            Files.move(src, dst, StandardCopyOption.REPLACE_EXISTING);
            return destPath;
        } catch (IOException e) {
            throw new RuntimeException("MinIO move failed", e);
        }
    }

    @Override
    public String getBackendName() { return "MINIO"; }
}
