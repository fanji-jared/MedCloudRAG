package com.qiwenshare.file.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qiwenshare.file.domain.FileBean;
import com.qiwenshare.file.domain.UserFile;
import com.qiwenshare.file.mapper.FileMapper;
import com.qiwenshare.file.mapper.UserFileMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class DataMigrationService {

    @Resource
    private UnifiedStorageService unifiedStorageService;

    @Resource
    private FileMapper fileMapper;

    @Resource
    private UserFileMapper userFileMapper;

    public void migrateHistoricalFiles() {
        log.info("开始迁移历史文件到统一存储路径...");

        List<FileBean> files = fileMapper.selectList(null);
        
        int successCount = 0;
        int skipCount = 0;
        int failCount = 0;

        for (FileBean file : files) {
            try {
                String oldPath = file.getFileUrl();
                
                if (oldPath == null || oldPath.isEmpty()) {
                    log.warn("文件URL为空，跳过: fileId={}", file.getFileId());
                    skipCount++;
                    continue;
                }

                if (oldPath.startsWith(unifiedStorageService.getPrefixPath() + "/")) {
                    log.debug("文件已是新格式，跳过: {}", oldPath);
                    skipCount++;
                    continue;
                }

                UserFile userFile = userFileMapper.selectOne(
                    new LambdaQueryWrapper<UserFile>()
                        .eq(UserFile::getFileId, file.getFileId())
                );
                
                if (userFile == null) {
                    log.warn("找不到对应的UserFile，跳过: fileId={}", file.getFileId());
                    skipCount++;
                    continue;
                }

                String fileName = userFile.getFileName() + "." + userFile.getExtendName();
                String newPath = unifiedStorageService.generateFilePath(
                    userFile.getUserFileId(), fileName);
                
                int counter = 0;
                while (unifiedStorageService.fileExists(newPath)) {
                    counter++;
                    String newFileName = userFile.getFileName() + "_" + counter + "." + userFile.getExtendName();
                    newPath = unifiedStorageService.generateFilePath(
                        userFile.getUserFileId(), newFileName);
                }
                
                unifiedStorageService.moveFile(oldPath, newPath);
                
                file.setFileUrl(newPath);
                file.setStorageType(2);
                fileMapper.updateById(file);
                
                successCount++;
                log.info("文件迁移成功: {} -> {}", oldPath, newPath);
                
            } catch (Exception e) {
                failCount++;
                log.error("文件迁移失败: fileId={}", file.getFileId(), e);
            }
        }
        
        log.info("文件迁移完成，成功: {}, 跳过: {}, 失败: {}", successCount, skipCount, failCount);
    }

    public MigrationStatus getMigrationStatus() {
        List<FileBean> files = fileMapper.selectList(null);
        
        int totalCount = files.size();
        int migratedCount = 0;
        int pendingCount = 0;
        
        for (FileBean file : files) {
            String fileUrl = file.getFileUrl();
            if (fileUrl != null && fileUrl.startsWith(unifiedStorageService.getPrefixPath() + "/")) {
                migratedCount++;
            } else {
                pendingCount++;
            }
        }
        
        return new MigrationStatus(totalCount, migratedCount, pendingCount);
    }

    public static class MigrationStatus {
        private int totalCount;
        private int migratedCount;
        private int pendingCount;
        
        public MigrationStatus(int totalCount, int migratedCount, int pendingCount) {
            this.totalCount = totalCount;
            this.migratedCount = migratedCount;
            this.pendingCount = pendingCount;
        }
        
        public int getTotalCount() {
            return totalCount;
        }
        
        public int getMigratedCount() {
            return migratedCount;
        }
        
        public int getPendingCount() {
            return pendingCount;
        }
        
        public double getProgress() {
            if (totalCount == 0) return 100.0;
            return (double) migratedCount / totalCount * 100;
        }
    }
}
