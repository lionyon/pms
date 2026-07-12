package com.pms.document.task;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class FileCleanupTask {

    @Value("${file.temp.dir:/tmp/pms-documents}")
    private String tempDir;

    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupTempFiles() {
        log.info("开始清理临时文件...");
        Path tempPath = Paths.get(tempDir);
        if (!Files.exists(tempPath)) {
            log.info("临时目录不存在: {}", tempDir);
            return;
        }

        File dir = tempPath.toFile();
        File[] files = dir.listFiles();
        if (files == null || files.length == 0) {
            log.info("没有需要清理的临时文件");
            return;
        }

        Instant cutoff = Instant.now().minus(24, ChronoUnit.HOURS);
        int deletedCount = 0;
        for (File file : files) {
            if (file.lastModified() < cutoff.toEpochMilli()) {
                if (file.delete()) {
                    deletedCount++;
                }
            }
        }

        log.info("临时文件清理完成，删除 {} 个文件", deletedCount);
    }
}