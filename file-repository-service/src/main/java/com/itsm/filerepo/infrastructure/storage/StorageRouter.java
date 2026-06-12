package com.itsm.filerepo.infrastructure.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class StorageRouter {

    private static final Logger log = LoggerFactory.getLogger(StorageRouter.class);
    private final Map<String, StorageBackend> backends = new ConcurrentHashMap<>();
    private final Map<String, String> tenantBackendPrefs = new ConcurrentHashMap<>();
    private final StorageBackend defaultBackend;

    public StorageRouter(LocalStorageBackend local, MinioStorageBackend minio) {
        this.defaultBackend = minio;
        backends.put("LOCAL", local);
        backends.put("MINIO", minio);
        // S3, GCS, Azure registered in production
    }

    public StorageBackend selectBackend(String tenantId) {
        String preferred = tenantBackendPrefs.getOrDefault(tenantId, "MINIO");
        StorageBackend backend = backends.getOrDefault(preferred, defaultBackend);
        log.debug("Selected backend '{}' for tenant '{}'", backend.getBackendName(), tenantId);
        return backend;
    }

    public StorageBackend getBackend(String name) {
        return backends.getOrDefault(name.toUpperCase(), defaultBackend);
    }

    public String getBackendName(String tenantId) {
        return selectBackend(tenantId).getBackendName();
    }

    public void setTenantBackend(String tenantId, String backendName) {
        tenantBackendPrefs.put(tenantId, backendName.toUpperCase());
    }
}
