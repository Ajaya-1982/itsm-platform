package com.itsm.rule.infrastructure;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.itsm.common.util.TenantUtils;
import com.itsm.rule.domain.model.Rule;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Component
public class RuleCache {

    private final Cache<String, List<Rule>> l1Cache;
    private final RedisTemplate<String, Object> redisTemplate;

    public RuleCache(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.l1Cache = Caffeine.newBuilder()
                .maximumSize(5_000)
                .expireAfterWrite(Duration.ofMinutes(10))
                .recordStats()
                .build();
    }

    public Optional<List<Rule>> get(String key) {
        @SuppressWarnings("unchecked")
        List<Rule> cached = l1Cache.getIfPresent(key);
        if (cached != null) return Optional.of(cached);

        @SuppressWarnings("unchecked")
        List<Rule> fromRedis = (List<Rule>) redisTemplate.opsForValue().get(key);
        if (fromRedis != null) {
            l1Cache.put(key, fromRedis);
            return Optional.of(fromRedis);
        }
        return Optional.empty();
    }

    public void put(String key, List<Rule> rules) {
        l1Cache.put(key, rules);
        redisTemplate.opsForValue().set(key, rules, Duration.ofHours(1));
    }

    public void invalidate(String key) {
        l1Cache.invalidate(key);
        redisTemplate.delete(key);
    }

    public void invalidateAll(String tenantId) {
        l1Cache.asMap().keySet().removeIf(k -> k.startsWith(tenantId + ":"));
    }
}
