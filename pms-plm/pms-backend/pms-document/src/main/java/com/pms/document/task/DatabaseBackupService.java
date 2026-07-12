package com.pms.document.task;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseBackupService {

    private final MinioClient minioClient;

    @Value("${minio.bucket:documents}")
    private String bucket;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.datasource.username}")
    private String datasourceUsername;

    @Value("${spring.datasource.password}")
    private String datasourcePassword;

    @Scheduled(cron = "0 0 3 * * ?")
    public void backupDatabase() {
        log.info("开始数据库备份...");
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String backupFileName = "backup-" + dateStr + ".sql";
        File backupFile = null;

        try {
            String host = extractHost(datasourceUrl);
            String database = extractDatabase(datasourceUrl);

            backupFile = File.createTempFile("db-backup-", ".sql");
            ProcessBuilder pb = new ProcessBuilder(
                    "mysqldump",
                    "-h", host,
                    "-u", datasourceUsername,
                    "-p" + datasourcePassword,
                    "--single-transaction",
                    "--routines",
                    "--triggers",
                    database
            );
            pb.redirectOutput(backupFile);
            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode == 0 && backupFile.length() > 0) {
                try (InputStream is = new FileInputStream(backupFile)) {
                    minioClient.putObject(
                            PutObjectArgs.builder()
                                    .bucket(bucket)
                                    .object("backups/" + backupFileName)
                                    .stream(is, backupFile.length(), -1)
                                    .contentType("application/sql")
                                    .build());
                }
                log.info("数据库备份成功: {} ({} bytes)", backupFileName, backupFile.length());
            } else {
                log.error("mysqldump 执行失败, exitCode: {}", exitCode);
            }
        } catch (Exception e) {
            log.error("数据库备份失败", e);
        } finally {
            if (backupFile != null && backupFile.exists()) {
                backupFile.delete();
            }
        }

        // Cleanup old backups (keep 7 days)
        cleanupOldBackups();
    }

    private void cleanupOldBackups() {
        try {
            String cutoffDate = LocalDate.now().minusDays(7).format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            Iterable<io.minio.Result<io.minio.messages.Item>> results = minioClient.listObjects(
                    io.minio.ListObjectsArgs.builder().bucket(bucket).prefix("backups/").build());

            for (io.minio.Result<io.minio.messages.Item> result : results) {
                io.minio.messages.Item item = result.get();
                String objectName = item.objectName();
                String fileDate = objectName.replace("backups/backup-", "").replace(".sql", "");
                if (fileDate.compareTo(cutoffDate) < 0) {
                    minioClient.removeObject(
                            io.minio.RemoveObjectArgs.builder().bucket(bucket).object(objectName).build());
                    log.info("删除过期备份: {}", objectName);
                }
            }
        } catch (Exception e) {
            log.error("清理过期备份失败", e);
        }
    }

    private String extractHost(String url) {
        // jdbc:mysql://host:port/database
        try {
            String hostPart = url.substring(url.indexOf("//") + 2);
            int portIdx = hostPart.indexOf(":");
            int dbIdx = hostPart.indexOf("/");
            return hostPart.substring(0, portIdx > 0 ? portIdx : dbIdx);
        } catch (Exception e) {
            return "localhost";
        }
    }

    private String extractDatabase(String url) {
        try {
            String afterLastSlash = url.substring(url.lastIndexOf("/") + 1);
            int queryIdx = afterLastSlash.indexOf("?");
            return queryIdx > 0 ? afterLastSlash.substring(0, queryIdx) : afterLastSlash;
        } catch (Exception e) {
            return "pms";
        }
    }
}