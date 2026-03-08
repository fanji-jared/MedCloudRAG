package com.qiwenshare.file.service;

import io.minio.*;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.InputStream;

@Slf4j
@Service
public class UnifiedStorageService {

    @Value("${storage.minio.endpoint}")
    private String endpoint;

    @Value("${storage.minio.access-key}")
    private String accessKey;

    @Value("${storage.minio.secret-key}")
    private String secretKey;

    @Value("${storage.minio.bucket}")
    private String bucket;

    @Value("${storage.prefix-path}")
    private String prefixPath;

    private MinioClient minioClient;

    @PostConstruct
    public void init() {
        minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        log.info("UnifiedStorageService initialized with bucket: {}, prefixPath: {}", bucket, prefixPath);
    }

    public String generateFilePath(String userFileId, String fileName) {
        return prefixPath + "/file/" + userFileId + "/" + fileName;
    }

    public String generateKbPath(String kbId, String location) {
        return prefixPath + "/kb/" + kbId + "/" + location;
    }

    public String generateThumbPath(String userFileId) {
        return prefixPath + "/thumb/" + userFileId + ".jpg";
    }

    public void moveFile(String sourcePath, String targetPath) throws Exception {
        minioClient.copyObject(
                CopyObjectArgs.builder()
                        .bucket(bucket)
                        .object(targetPath)
                        .source(CopySource.builder()
                                .bucket(bucket)
                                .object(sourcePath)
                                .build())
                        .build()
        );

        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(bucket)
                        .object(sourcePath)
                        .build()
        );

        log.info("文件移动成功: {} -> {}", sourcePath, targetPath);
    }

    public void copyFile(String sourcePath, String targetPath) throws Exception {
        minioClient.copyObject(
                CopyObjectArgs.builder()
                        .bucket(bucket)
                        .object(targetPath)
                        .source(CopySource.builder()
                                .bucket(bucket)
                                .object(sourcePath)
                                .build())
                        .build()
        );

        log.info("文件复制成功: {} -> {}", sourcePath, targetPath);
    }

    public void uploadFile(String objectPath, InputStream inputStream, long size) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectPath)
                        .stream(inputStream, size, -1)
                        .build()
        );
        log.info("文件上传成功: {}", objectPath);
    }

    public void uploadFile(String objectPath, InputStream inputStream, long size, String contentType) throws Exception {
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectPath)
                        .stream(inputStream, size, -1)
                        .contentType(contentType)
                        .build()
        );
        log.info("文件上传成功: {}", objectPath);
    }

    public InputStream downloadFile(String objectPath) throws Exception {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectPath)
                        .build()
        );
    }

    public void deleteFile(String objectPath) throws Exception {
        minioClient.removeObject(
                RemoveObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectPath)
                        .build()
        );
        log.info("文件删除成功: {}", objectPath);
    }

    public boolean fileExists(String objectPath) {
        try {
            minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectPath)
                            .build()
            );
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public long getFileSize(String objectPath) throws Exception {
        StatObjectResponse stat = minioClient.statObject(
                StatObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectPath)
                        .build()
        );
        return stat.size();
    }

    public String getContentType(String objectPath) throws Exception {
        StatObjectResponse stat = minioClient.statObject(
                StatObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectPath)
                        .build()
        );
        return stat.contentType();
    }

    public void deleteDirectory(String prefix) throws Exception {
        Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(bucket)
                        .prefix(prefix)
                        .recursive(true)
                        .build()
        );

        for (Result<Item> result : results) {
            Item item = result.get();
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(item.objectName())
                            .build()
            );
        }
        log.info("目录删除成功: {}", prefix);
    }

    public String getBucket() {
        return bucket;
    }

    public String getPrefixPath() {
        return prefixPath;
    }

    public MinioClient getMinioClient() {
        return minioClient;
    }
}
