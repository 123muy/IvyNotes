package org.example.ivynotes.service.impl;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.common.BusinessException;
import org.example.ivynotes.common.ErrorCode;
import org.example.ivynotes.service.UploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * 文件上传服务实现（MinIO）
 */
@Slf4j
@Service
public class UploadServiceImpl implements UploadService {

    private final MinioClient minioClient;
    private final String bucket;
    private final String endpoint;

    public UploadServiceImpl(@Value("${minio.endpoint}") String endpoint,
                              @Value("${minio.access-key}") String accessKey,
                              @Value("${minio.secret-key}") String secretKey,
                              @Value("${minio.bucket}") String bucket,
                              @Value("${minio.region}") String region) {
        this.endpoint = endpoint;
        this.bucket = bucket;
        this.minioClient = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .region(region)
                .build();
    }

    @Override
    public String uploadImage(MultipartFile file) {
        // 校验文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException(ErrorCode.FILE_TYPE_ERROR);
        }
        String ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!ext.matches("\\.(jpg|jpeg|png|gif|webp|bmp)$")) {
            throw new BusinessException(ErrorCode.FILE_TYPE_ERROR.getCode(), "仅支持 jpg/jpeg/png/gif/webp/bmp 格式");
        }
        // 校验文件大小 (10MB)
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BusinessException(ErrorCode.FILE_TOO_LARGE);
        }
        // 确保 Bucket 存在
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("自动创建 MinIO Bucket: {}", bucket);
            }
        } catch (Exception e) {
            log.error("MinIO Bucket 检查/创建失败", e);
            throw new BusinessException(500, "存储服务异常: " + e.getMessage());
        }
        // 生成唯一文件名
        String objectName = "images/" + UUID.randomUUID().toString().replace("-", "") + ext;
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
            String url = endpoint + "/" + bucket + "/" + objectName;
            log.info("图片上传成功: {}", url);
            return url;
        } catch (Exception e) {
            log.error("图片上传失败", e);
            throw new BusinessException(500, "图片上传失败: " + e.getMessage());
        }
    }
}