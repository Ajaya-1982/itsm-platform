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

@Component
public class LocalStorageBackend implements StorageBackend {

    private static final Logger log = LoggerFactory.getLogger(LocalStorageBackend.class);
    private final Path basePath;

    public LocalStorageBackend(@Value("${file.storage.local.path:/data/files}") String path) {
        this.basePath = Path.of(path);
        try { Files.createDirectories(basePath); } catch (IOException e) {
            throw new RuntimeException("Cannot create storage directory: " + path, e);
        }
        log.info("Local storage backend: {}", basePath.toAbsolutePath());
    }

    @Override
    public String store(InputStream stream, String path, Map<String, String> metadata) {
        try {
            Path target = basePath.resolve(path);
            Files.createDirectories(target.getParent());
            Files.copy(stream, target, StandardCopyOption.REPLACE_EXISTING);

            // Store metadata alongside
            if (metadata != null && !metadata.isEmpty()) {
                Path metaPath = basePath.resolve(path + ".meta");
                Files.writeString(metaPath, metadata.toString());
            }
            log.debug("Local stored: {} ({} bytes)", path, Files.size(target));
            return target.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + path, e);
        }
    }

    @Override
    public InputStream retrieve(String path) {
        try {
            Path target = basePath.resolve(path);
            if (!Files.exists(target)) {
                // Try absolute path for backwards compatibility
                target = Path.of(path);
            }
            return new BufferedInputStream(Files.newInputStream(target));
        } catch (IOException e) {
            throw new RuntimeException("File not found: " + path, e);
        }
    }

    @Override
    public boolean delete(String path) {
        try {
            boolean result = Files.deleteIfExists(basePath.resolve(path));
            try { Files.deleteIfExists(basePath.resolve(path + ".meta")); } catch (Exception ignored) {}
            return result;
        } catch (IOException e) { return false; }
    }

    @Override
    public boolean exists(String path) {
        Path target = basePath.resolve(path);
        return Files.exists(target) || Files.exists(Path.of(path));
    }

    @Override
    public Map<String, String> getMetadata(String path) {
        try {
            Path metaPath = basePath.resolve(path + ".meta");
            if (Files.exists(metaPath)) {
                String content = Files.readString(metaPath);
                Map<String, String> meta = new java.util.HashMap<>();
                for (String pair : content.replaceAll("[{} ]", "").split(",")) {
                    String[] kv = pair.split("=");
                    if (kv.length == 2) meta.put(kv[0], kv[1]);
                }
                return meta;
            }
        } catch (Exception e) { /* no metadata */ }
        return Map.of();
    }

    @Override
    public URL generatePresignedUrl(String path, Duration expiry) {
        return null; // Local storage doesn't support presigned URLs
    }

    @Override
    public String copy(String src, String dst) {
        try { Files.copy(basePath.resolve(src), basePath.resolve(dst),
                StandardCopyOption.REPLACE_EXISTING); return dst; }
        catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override
    public String move(String src, String dst) {
        try { Files.move(basePath.resolve(src), basePath.resolve(dst),
                StandardCopyOption.REPLACE_EXISTING); return dst; }
        catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override
    public String getBackendName() { return "LOCAL"; }
}
