package org.example.ivynotes.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redis 缓存服务 - 含穿透/击穿防护
 */
@Slf4j
@Component
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    public CacheService(RedisTemplate<String, Object> redisTemplate,
                        StringRedisTemplate stringRedisTemplate) {
        this.redisTemplate = redisTemplate;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 缓存穿透防护：查询不存在的数据也缓存空值
     * @param key 缓存 key
     * @param ttl 正常数据过期时间（秒）
     * @param nullTtl 空值缓存过期时间（秒）
     * @param loader 数据库查询函数
     */
    @SuppressWarnings("unchecked")
    public <T> T getWithPenetrationProtection(String key, long ttl, long nullTtl, Supplier<T> loader) {
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            // 检查是否为 NULL 标记
            if (cached instanceof String && "NULL".equals(cached)) {
                return null;
            }
            return (T) cached;
        }

        T data = loader.get();
        if (data == null) {
            // 缓存空值，防止穿透
            redisTemplate.opsForValue().set(key, "NULL", nullTtl, TimeUnit.SECONDS);
            return null;
        }
        redisTemplate.opsForValue().set(key, data, ttl, TimeUnit.SECONDS);
        return data;
    }

    /**
     * 缓存击穿防护：互斥锁 + 缓存
     * @param key 缓存 key
     * @param ttl 过期时间（秒）
     * @param loader 数据库查询函数
     */
    @SuppressWarnings("unchecked")
    public <T> T getWithBreakdownProtection(String key, long ttl, Supplier<T> loader) {
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            if (cached instanceof String && "NULL".equals(cached)) {
                return null;
            }
            return (T) cached;
        }

        String lockKey = "lock:" + key;
        // 尝试获取分布式锁
        Boolean locked = stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);

        if (Boolean.TRUE.equals(locked)) {
            try {
                // 双重检查
                cached = redisTemplate.opsForValue().get(key);
                if (cached != null) {
                    if (cached instanceof String && "NULL".equals(cached)) {
                        return null;
                    }
                    return (T) cached;
                }

                T data = loader.get();
                if (data == null) {
                    redisTemplate.opsForValue().set(key, "NULL", 60, TimeUnit.SECONDS);
                    return null;
                }
                redisTemplate.opsForValue().set(key, data, ttl, TimeUnit.SECONDS);
                return data;
            } finally {
                stringRedisTemplate.delete(lockKey);
            }
        }

        // 未获取锁，等待后递归重试
        try {
            Thread.sleep(100);
        } catch (InterruptedException ignored) {}
        return getWithBreakdownProtection(key, ttl, loader);
    }

    /**
     * 删除缓存
     */
    public void evict(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 删除所有匹配 pattern 的缓存
     */
    public void evictPattern(String pattern) {
        var keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
}