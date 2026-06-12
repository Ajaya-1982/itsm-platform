package com.itsm.filerepo.infrastructure.storage;

import java.io.InputStream;
import java.net.URL;
import java.util.Map;

public interface StorageBackend {
    String store(InputStream stream, String path, Map<String, String> metadata);
    InputStream retrieve(String path);
    boolean delete(String path);
    boolean exists(String path);
    Map<String, String> getMetadata(String path);
    URL generatePresignedUrl(String path, java.time.Duration expiry);
    String copy(String sourcePath, String destPath);
    String move(String sourcePath, String destPath);
    String getBackendName();
}
