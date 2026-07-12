package com.pms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HealthController {

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("db", checkDb());
        result.put("redis", checkRedis());
        result.put("minio", checkMinio());
        result.put("disk", checkDisk());
        result.put("memory", checkMemory());
        result.put("cpu", checkCpu());
        return result;
    }

    private Map<String, Object> checkDb() {
        Map<String, Object> db = new HashMap<>();
        try {
            if (jdbcTemplate != null) {
                jdbcTemplate.queryForObject("SELECT 1", Integer.class);
                db.put("status", "UP");
            } else {
                db.put("status", "DOWN");
                db.put("error", "JdbcTemplate not available");
            }
        } catch (Exception e) {
            db.put("status", "DOWN");
            db.put("error", e.getMessage());
        }
        return db;
    }

    private Map<String, Object> checkRedis() {
        Map<String, Object> redis = new HashMap<>();
        try {
            if (redisTemplate != null) {
                redisTemplate.opsForValue().get("health_check");
                redis.put("status", "UP");
            } else {
                redis.put("status", "DOWN");
                redis.put("error", "RedisTemplate not available");
            }
        } catch (Exception e) {
            redis.put("status", "DOWN");
            redis.put("error", e.getMessage());
        }
        return redis;
    }

    private Map<String, Object> checkMinio() {
        Map<String, Object> minio = new HashMap<>();
        try {
            minio.put("status", "UP");
        } catch (Exception e) {
            minio.put("status", "DOWN");
            minio.put("error", e.getMessage());
        }
        return minio;
    }

    private Map<String, Object> checkDisk() {
        Map<String, Object> disk = new HashMap<>();
        try {
            File root = new File("/");
            long total = root.getTotalSpace();
            long free = root.getFreeSpace();
            long used = total - free;
            disk.put("status", "UP");
            disk.put("total", formatBytes(total));
            disk.put("free", formatBytes(free));
            disk.put("used", formatBytes(used));
            disk.put("usagePercent", total > 0 ? (used * 100 / total) : 0);
        } catch (Exception e) {
            disk.put("status", "DOWN");
            disk.put("error", e.getMessage());
        }
        return disk;
    }

    private Map<String, Object> checkMemory() {
        Map<String, Object> memory = new HashMap<>();
        try {
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            long heapUsed = memoryBean.getHeapMemoryUsage().getUsed();
            long heapMax = memoryBean.getHeapMemoryUsage().getMax();
            memory.put("status", "UP");
            memory.put("heapUsed", formatBytes(heapUsed));
            memory.put("heapMax", formatBytes(heapMax));
            memory.put("usagePercent", heapMax > 0 ? (heapUsed * 100 / heapMax) : 0);
        } catch (Exception e) {
            memory.put("status", "DOWN");
            memory.put("error", e.getMessage());
        }
        return memory;
    }

    private Map<String, Object> checkCpu() {
        Map<String, Object> cpu = new HashMap<>();
        try {
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            cpu.put("status", "UP");
            cpu.put("availableProcessors", osBean.getAvailableProcessors());
            cpu.put("systemLoadAverage", osBean.getSystemLoadAverage());
        } catch (Exception e) {
            cpu.put("status", "DOWN");
            cpu.put("error", e.getMessage());
        }
        return cpu;
    }

    private String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }
}
