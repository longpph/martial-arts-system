package com.martialartssystem.service.common;

import com.martialartssystem.exception.BusinessRuleException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Kiểm tra tính hợp lệ của tệp ảnh tải lên và sinh tên tệp an toàn (dùng chung cho Local và Cloud S3).
 */
@Component
public class ImageUploadValidator {

    private static final long MAX_IMAGE_SIZE_BYTES = 10L * 1024L * 1024L;

    // Hỗ trợ các định dạng ảnh raster phổ biến (chặn SVG để phòng tránh Stored XSS)
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "jfif", "png", "webp", "gif", "avif", "bmp", "tif", "tiff", "heic", "heif"
    );

    private static final Map<String, String> CONTENT_TYPE_TO_EXTENSION = Map.ofEntries(
            Map.entry("image/jpeg", "jpg"),
            Map.entry("image/jpg", "jpg"),
            Map.entry("image/pjpeg", "jpg"),
            Map.entry("image/png", "png"),
            Map.entry("image/webp", "webp"),
            Map.entry("image/gif", "gif"),
            Map.entry("image/avif", "avif"),
            Map.entry("image/bmp", "bmp"),
            Map.entry("image/x-ms-bmp", "bmp"),
            Map.entry("image/tiff", "tiff"),
            Map.entry("image/heic", "heic"),
            Map.entry("image/heif", "heif"),
            Map.entry("image/heic-sequence", "heic"),
            Map.entry("image/heif-sequence", "heif")
    );

    private static final Map<String, String> EXTENSION_TO_CONTENT_TYPE = Map.ofEntries(
            Map.entry("jpg", "image/jpeg"),
            Map.entry("jpeg", "image/jpeg"),
            Map.entry("jfif", "image/jpeg"),
            Map.entry("png", "image/png"),
            Map.entry("webp", "image/webp"),
            Map.entry("gif", "image/gif"),
            Map.entry("avif", "image/avif"),
            Map.entry("bmp", "image/bmp"),
            Map.entry("tif", "image/tiff"),
            Map.entry("tiff", "image/tiff"),
            Map.entry("heic", "image/heic"),
            Map.entry("heif", "image/heif")
    );

    public ValidatedImage validate(MultipartFile file, String folder, String filenamePrefix) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("IMAGE_EMPTY", "Vui lòng chọn một tệp hình ảnh để tải lên.");
        }
        if (file.getSize() > MAX_IMAGE_SIZE_BYTES) {
            throw new BusinessRuleException("IMAGE_TOO_LARGE", "Dung lượng ảnh tối đa là 10 MB.");
        }

        String extension = resolveValidatedExtension(file);
        String safeFolder = sanitizeSegment(folder);
        String safePrefix = sanitizeSegment(filenamePrefix);
        if (safeFolder.isEmpty()) {
            throw new BusinessRuleException("INVALID_STORAGE_FOLDER", "Thư mục lưu ảnh không hợp lệ.");
        }

        // Dùng trọn 32 ký tự hex UUID (128-bit) để tên tệp không thể đoán trước trên bucket công khai
        String fileName = (safePrefix.isEmpty() ? "img" : safePrefix)
                + "-" + UUID.randomUUID().toString().replace("-", "")
                + "." + extension;

        String contentType = EXTENSION_TO_CONTENT_TYPE.getOrDefault(extension, "application/octet-stream");
        return new ValidatedImage(safeFolder, fileName, extension, contentType);
    }

    private String resolveValidatedExtension(MultipartFile file) {
        String rawContentType = file.getContentType();
        String contentType = rawContentType == null ? "" : rawContentType.trim().toLowerCase(Locale.ROOT);
        int semicolonIndex = contentType.indexOf(';');
        if (semicolonIndex >= 0) {
            contentType = contentType.substring(0, semicolonIndex).trim();
        }

        if ("image/svg+xml".equals(contentType)) {
            throw new BusinessRuleException("UNSUPPORTED_IMAGE_TYPE",
                    "Không hỗ trợ định dạng SVG. Vui lòng chọn ảnh JPG, PNG, WebP, GIF, AVIF, BMP, TIFF hoặc HEIC.");
        }

        String extFromName = extractExtension(file.getOriginalFilename());
        if (!extFromName.isEmpty() && !ALLOWED_EXTENSIONS.contains(extFromName)) {
            throw new BusinessRuleException("UNSUPPORTED_IMAGE_TYPE",
                    "Định dạng ảnh ." + extFromName + " chưa được hỗ trợ. Chấp nhận: JPG, JPEG, JFIF, PNG, WebP, GIF, AVIF, BMP, TIFF, HEIC, HEIF.");
        }

        if (!contentType.isEmpty() && !"application/octet-stream".equals(contentType)) {
            String mappedExt = CONTENT_TYPE_TO_EXTENSION.get(contentType);
            if (mappedExt == null) {
                throw new BusinessRuleException("UNSUPPORTED_IMAGE_TYPE",
                        "Tệp tải lên không phải hình ảnh hợp lệ. Chấp nhận: JPG, PNG, WebP, GIF, AVIF, BMP, TIFF, HEIC, HEIF.");
            }
            return extFromName.isEmpty() ? mappedExt : extFromName;
        }

        if (extFromName.isEmpty()) {
            throw new BusinessRuleException("UNSUPPORTED_IMAGE_TYPE",
                    "Không xác định được định dạng ảnh. Vui lòng chọn tệp JPG, PNG, WebP, GIF, AVIF, BMP, TIFF hoặc HEIC.");
        }
        return extFromName;
    }

    private String extractExtension(String filename) {
        if (filename == null) {
            return "";
        }
        String trimmed = filename.trim();
        int dotIndex = trimmed.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == trimmed.length() - 1) {
            return "";
        }
        return trimmed.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }

    private String sanitizeSegment(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "");
    }

    public record ValidatedImage(
            String safeFolder,
            String fileName,
            String extension,
            String contentType
    ) {
    }
}
