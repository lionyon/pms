package com.pms.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RedisUtils {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void set(String key, Object value) {
        if (key == null || value == null) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(key, value);
        } catch (Exception e) {
            log.error("Redis set error: key={}", key, e);
        }
    }

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        if (key == null || value == null) {
            return;
        }
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            log.error("Redis set error: key={}", key, e);
        }
    }

    public Object get(String key) {
        if (key == null) {
            return null;
        }
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("Redis get error: key={}", key, e);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        Object value = get(key);
        if (value == null) {
            return null;
        }
        if (clazz.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    public boolean delete(String key) {
        if (key == null) {
            return false;
        }
        try {
            Boolean result = redisTemplate.delete(key);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Redis delete error: key={}", key, e);
            return false;
        }
    }

    public boolean delete(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return false;
        }
        try {
            Long result = redisTemplate.delete(keys);
            return result != null && result > 0;
        } catch (Exception e) {
            log.error("Redis delete batch error", e);
            return false;
        }
    }

    public boolean expire(String key, long timeout, TimeUnit unit) {
        if (key == null) {
            return false;
        }
        try {
            Boolean result = redisTemplate.expire(key, timeout, unit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Redis expire error: key={}", key, e);
            return false;
        }
    }

    public long getExpire(String key) {
        if (key == null) {
            return -1;
        }
        try {
            Long expire = redisTemplate.getExpire(key);
            return expire != null ? expire : -1;
        } catch (Exception e) {
            log.error("Redis getExpire error: key={}", key, e);
            return -1;
        }
    }

    public boolean hasKey(String key) {
        if (key == null) {
            return false;
        }
        try {
            Boolean result = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Redis hasKey error: key={}", key, e);
            return false;
        }
    }

    public long incr(String key, long delta) {
        if (key == null) {
            return -1;
        }
        try {
            Long result = redisTemplate.opsForValue().increment(key, delta);
            return result != null ? result : -1;
        } catch (Exception e) {
            log.error("Redis incr error: key={}", key, e);
            return -1;
        }
    }

    public long decr(String key, long delta) {
        if (key == null) {
            return -1;
        }
        try {
            Long result = redisTemplate.opsForValue().decrement(key, delta);
            return result != null ? result : -1;
        } catch (Exception e) {
            log.error("Redis decr error: key={}", key, e);
            return -1;
        }
    }

    public boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        if (key == null || value == null) {
            return false;
        }
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("Redis setIfAbsent error: key={}", key, e);
            return false;
        }
    }
}