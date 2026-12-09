package com.martialartssystem.service.common.impl;

import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.service.common.ImageStorageService;
import com.martialartssystem.service.common.ImageUploadValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Triển khai lưu trữ ảnh cục bộ trên ổ đĩa (mặc định cho môi trường dev và kiểm thử tự động).
 */
@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalImageStorageServiceImpl implements ImageStorageService {

    private static final String PUBLIC_PREFIX = "/uploads/";

    private final Path uploadRoot;
    private final ImageUploadValidator imageUploadValidator;

    public LocalImageStorageServiceImpl(
            @Value("${app.upload.dir:uploads}") String uploadDir,
            ImageUploadValidator imageUploadValidator
    ) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.imageUploadValidator = imageUploadValidator;
    }

    @Override
    public String storeImage(MultipartFile file, String folder, String filenamePrefix) {
        ImageUploadValidator.ValidatedImage validated = imageUploadValidator.validate(file, folder, filenamePrefix);

        Path targetDir = uploadRoot.resolve(validated.safeFolder()).normalize();
        Path targetFile = targetDir.resolve(validated.fileName()).normalize();
        if (!targetFile.startsWith(uploadRoot)) {
            throw new BusinessRuleException("INVALID_STORAGE_PATH", "Đường dẫn lưu tệp không hợp lệ.");
        }

        try {
            Files.createDirectories(targetDir);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new BusinessRuleException("IMAGE_STORAGE_FAILED", "Không thể lưu tệp hình ảnh lên máy chủ. Vui lòng thử lại.");
        }

        return PUBLIC_PREFIX + validated.safeFolder() + "/" + validated.fileName();
    }

    @Override
    public void deleteManagedImage(String publicUrl) {
        if (publicUrl == null || !publicUrl.startsWith(PUBLIC_PREFIX)) {
            return;
        }
        String relativePath = publicUrl.substring(PUBLIC_PREFIX.length());
        if (relativePath.isBlank() || relativePath.contains("..")) {
            return;
        }
        Path candidate = uploadRoot.resolve(relativePath).normalize();
        if (!candidate.startsWith(uploadRoot)) {
            return;
        }
        try {
            Files.deleteIfExists(candidate);
        } catch (IOException ignored) {
            // Không chặn giao dịch DB nếu tệp vật lý đã bị gỡ trước đó
        }
    }
}
