package com.example.util;

import java.util.logging.Level;
import java.util.logging.Logger;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.params.SetParams;

/**
 * Redis 工具类：提供缓存能力，用于公告缓存、选课分布式锁等。
 * 连接池懒加载，未配置 Redis 时静默降级。
 */
public class RedisUtil {
    private static final Logger LOGGER = Logger.getLogger(RedisUtil.class.getName());
    private static JedisPool pool;
    private static boolean available;

    static {
        JedisPool p = null;
        boolean ok = false;
        try {
            JedisPoolConfig config = new JedisPoolConfig();
            config.setMaxTotal(20);
            config.setMaxIdle(10);
            config.setMinIdle(2);
            config.setTestOnBorrow(true);
            config.setMaxWait(java.time.Duration.ofMillis(3000));
            p = new JedisPool(config, "localhost", 6379, 3000);
            // 测试连接
            try (Jedis j = p.getResource()) {
                j.ping();
                ok = true;
                LOGGER.info("Redis 连接成功");
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, () -> "Redis 不可用，缓存功能降级: " + e.getMessage());
            p = null;
        }
        pool = p;
        available = ok;
    }

    public static boolean isAvailable() { return available; }

    private static Jedis getResource() {
        if (pool == null) return null;
        try { return pool.getResource(); } catch (Exception e) { return null; }
    }

    /** 获取缓存，不存在返回 null */
    public static String get(String key) {
        if (!available) return null;
        try (Jedis j = getResource()) {
            return j != null ? j.get(key) : null;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, e, () -> "Redis get 失败: " + key);
            return null;
        }
    }

    /** 设置缓存，过期时间秒 */
    public static void setex(String key, int seconds, String value) {
        if (!available) return;
        try (Jedis j = getResource()) {
            if (j != null) j.setex(key, seconds, value);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, e, () -> "Redis setex 失败: " + key);
        }
    }

    /** 删除缓存 */
    public static void del(String key) {
        if (!available) return;
        try (Jedis j = getResource()) {
            if (j != null) j.del(key);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, e, () -> "Redis del 失败: " + key);
        }
    }

    /**
     * 分布式锁：尝试获取锁
     * @param lockKey 锁的 Key
     * @param ttlSeconds 锁自动释放时间（秒）
     * @return 是否获取成功
     */
    public static boolean tryLock(String lockKey, int ttlSeconds) {
        if (!available) return false;
        try (Jedis j = getResource()) {
            if (j == null) return false;
            String result = j.set(lockKey, "1", SetParams.setParams().nx().ex(ttlSeconds));
            return "OK".equals(result);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, e, () -> "Redis 获取锁失败: " + lockKey);
            return false;
        }
    }

    /** 释放分布式锁 */
    public static void unlock(String lockKey) {
        del(lockKey);
    }

    /** 关闭连接池 */
    public static void shutdown() {
        if (pool != null) {
            try { pool.close(); } catch (Exception ignored) {}
            available = false;
            LOGGER.info("Redis 连接池已关闭");
        }
    }
}
