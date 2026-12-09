package com.martialartssystem.service.common.impl;

import com.martialartssystem.config.S3StorageProperties;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.service.common.ImageStorageService;
import com.martialartssystem.service.common.ImageUploadValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;

/**
 * Triển khai lưu trữ ảnh trên Cloud Object Storage chuẩn S3 (Cloudflare R2 / Supabase Storage S3).
 */
@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
public class S3ImageStorageServiceImpl implements ImageStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(S3ImageStorageServiceImpl.class);
    private static final String IMMUTABLE_CACHE_CONTROL = "public, max-age=31536000, immutable";

    private final S3Client s3Client;
    private final ImageUploadValidator imageUploadValidator;
    private final String bucket;
    private final String publicBaseUrl;
    private final String keyPrefix;

    public S3ImageStorageServiceImpl(
            S3Client s3Client,
            S3StorageProperties properties,
            ImageUploadValidator imageUploadValidator
    ) {
        this.s3Client = s3Client;
        this.imageUploadValidator = imageUploadValidator;
        this.bucket = requireNonBlank(properties.getBucket(), "app.storage.s3.bucket");
        this.publicBaseUrl = stripTrailingSlashes(
                requireNonBlank(properties.getPublicBaseUrl(), "app.storage.s3.public-base-url")
        );
        this.keyPrefix = normalizePrefix(properties.getKeyPrefix());
    }

    @Override
    public String storeImage(MultipartFile file, String folder, String filenamePrefix) {
        ImageUploadValidator.ValidatedImage validated = imageUploadValidator.validate(file, folder, filenamePrefix);
        String objectKey = buildObjectKey(validated.safeFolder(), validated.fileName());

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .contentType(validated.contentType())
                .cacheControl(IMMUTABLE_CACHE_CONTROL)
                .build();

        try (InputStream inputStream = file.getInputStream()) {
            s3Client.putObject(request, RequestBody.fromInputStream(inputStream, file.getSize()));
        } catch (IOException | SdkException ex) {
            LOGGER.error("Không thể tải tệp ảnh lên S3 bucket '{}' với key '{}': {}", bucket, objectKey, ex.getMessage());
            throw new BusinessRuleException("IMAGE_STORAGE_FAILED",
                    "Không thể lưu tệp hình ảnh lên dịch vụ lưu trữ đám mây. Vui lòng thử lại.");
        }

        return publicBaseUrl + "/" + objectKey;
    }

    @Override
    public void deleteManagedImage(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank()) {
            return;
        }
        String expectedBasePrefix = publicBaseUrl + "/";
        if (!publicUrl.startsWith(expectedBasePrefix)) {
            return;
        }

        String objectKey = publicUrl.substring(expectedBasePrefix.length());
        if (objectKey.isBlank() || objectKey.contains("..")) {
            return;
        }
        // Chỉ cho phép xóa object nằm trong vùng keyPrefix quản lý (tránh xóa nhầm mô hình 3D .glb hoặc tệp tĩnh)
        if (!keyPrefix.isEmpty() && !objectKey.startsWith(keyPrefix + "/")) {
            return;
        }

        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();
            s3Client.deleteObject(deleteRequest);
        } catch (SdkException ex) {
            // Không chặn giao dịch DB nếu tệp vật lý trên Cloud đã bị gỡ trước đó
            LOGGER.warn("Bỏ qua lỗi khi xóa ảnh cũ '{}' trên S3: {}", objectKey, ex.getMessage());
        }
    }

    private String buildObjectKey(String safeFolder, String fileName) {
        if (keyPrefix.isEmpty()) {
            return safeFolder + "/" + fileName;
        }
        return keyPrefix + "/" + safeFolder + "/" + fileName;
    }

    private static String normalizePrefix(String rawPrefix) {
        if (rawPrefix == null) {
            return "";
        }
        String trimmed = rawPrefix.trim();
        while (trimmed.startsWith("/")) {
            trimmed = trimmed.substring(1);
        }
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static String stripTrailingSlashes(String url) {
        String result = url.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String requireNonBlank(String value, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Thiếu cấu hình bắt buộc cho Cloud Storage: " + propertyName);
        }
        return value.trim();
    }
}
