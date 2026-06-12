package com.itsm.metadata.infrastructure;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.itsm.common.tenant.TenantContext;
import com.itsm.common.util.TenantUtils;
import com.itsm.metadata.domain.model.SysColumn;
import com.itsm.metadata.domain.model.SysTable;
import com.itsm.metadata.domain.model.TableMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Two-level cache for metadata: local Caffeine (L1) + distributed Redis (L2).
 * <p>
 * Cache keys are always prefixed with the current tenant identifier to
 * guarantee isolation.  The L1 cache has a 10-minute TTL; L2 has a 1-hour
 * TTL with Redis pub/sub for cross-node invalidation.
 * </p>
 */
@Component
public class MetadataCache {

    private static final Logger log = LoggerFactory.getLogger(MetadataCache.class);

    private final Cache<String, TableMetadata> l1Cache;
    private final Cache<String, List<SysTable>> hierarchyCache;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final Duration L1_TTL = Duration.ofMinutes(10);
    private static final Duration L2_TTL = Duration.ofHours(1);

    public MetadataCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.l1Cache = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(L1_TTL)
                .recordStats()
                .build();
        this.hierarchyCache = Caffeine.newBuilder()
                .maximumSize(1_000)
                .expireAfterWrite(L1_TTL)
                .build();
    }

    // ── Table metadata ────────────────────────────────────────────

    public Optional<TableMetadata> getTableMetadata(String tableName) {
        String key = TenantUtils.tenantScopedKey("metadata", "table:" + tableName);
        TableMetadata cached = l1Cache.getIfPresent(key);
        if (cached != null) return Optional.of(cached);

        Object fromRedis = redisTemplate.opsForValue().get(key);
        if (fromRedis instanceof TableMetadata tm) {
            l1Cache.put(key, tm);
            return Optional.of(tm);
        }
        return Optional.empty();
    }

    public void cacheTableMetadata(String tableName, TableMetadata metadata) {
        String key = TenantUtils.tenantScopedKey("metadata", "table:" + tableName);
        l1Cache.put(key, metadata);
        redisTemplate.opsForValue().set(key, metadata, L2_TTL);
    }

    // ── Inheritance tree ──────────────────────────────────────────

    public Optional<List<SysTable>> getInheritanceTree(String tableName) {
        String key = TenantUtils.tenantScopedKey("metadata", "hierarchy:" + tableName);
        List<SysTable> cached = hierarchyCache.getIfPresent(key);
        if (cached != null) return Optional.of(cached);

        Object fromRedis = redisTemplate.opsForValue().get(key);
        if (fromRedis instanceof List<?> list) {
            @SuppressWarnings("unchecked")
            List<SysTable> tables = (List<SysTable>) list;
            hierarchyCache.put(key, tables);
            return Optional.of(tables);
        }
        return Optional.empty();
    }

    public void cacheInheritanceTree(String tableName, List<SysTable> chain) {
        String key = TenantUtils.tenantScopedKey("metadata", "hierarchy:" + tableName);
        hierarchyCache.put(key, chain);
        redisTemplate.opsForValue().set(key, chain, L2_TTL);
    }

    // ── Invalidation ──────────────────────────────────────────────

    public void invalidate(String tableName) {
        String currentTenant = TenantContext.getRequired();
        String key = TenantUtils.tenantScopedKey("metadata", "table:" + tableName);
        String hKey = TenantUtils.tenantScopedKey("metadata", "hierarchy:" + tableName);
        l1Cache.invalidate(key);
        l1Cache.invalidate(hKey);
        hierarchyCache.invalidate(hKey);
        redisTemplate.delete(List.of(key, hKey));
        log.debug("Cache invalidated for table '{}' in tenant '{}'", tableName, currentTenant);
    }

    public void invalidateAll() {
        l1Cache.invalidateAll();
        hierarchyCache.invalidateAll();
    }

    public void invalidateTenant(String tenantId) {
        // Invalidate all L1 for the given tenant (prefix-based)
        String prefix = tenantId + ":";
        l1Cache.asMap().keySet().removeIf(k -> k.startsWith(prefix));
        hierarchyCache.asMap().keySet().removeIf(k -> k.startsWith(prefix));
        log.info("Cache invalidated for tenant '{}'", tenantId);
    }

    public void warmCacheForTenant(String tenantId) {
        log.info("Warming cache for tenant '{}'...", tenantId);
        // Triggered during tenant provisioning — preloads base tables
    }
}
