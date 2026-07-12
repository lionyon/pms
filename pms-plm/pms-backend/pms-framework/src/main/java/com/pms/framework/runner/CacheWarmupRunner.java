package com.pms.framework.runner;

import com.pms.common.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CacheWarmupRunner implements CommandLineRunner {

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public void run(String... args) {
        log.info("========== Cache Warmup Started ==========");
        try {
            warmupDictCache();
            warmupMenuCache();
            warmupDeptCache();
            warmupRoleCache();
            warmupConfigCache();
            log.info("========== Cache Warmup Completed ==========");
        } catch (Exception e) {
            log.error("Cache warmup failed: {}", e.getMessage(), e);
        }
    }

    private void warmupDictCache() {
        log.info("Warming up dict cache...");
    }

    private void warmupMenuCache() {
        log.info("Warming up menu cache...");
    }

    private void warmupDeptCache() {
        log.info("Warming up dept cache...");
    }

    private void warmupRoleCache() {
        log.info("Warming up role cache...");
    }

    private void warmupConfigCache() {
        log.info("Warming up config cache...");
    }
}