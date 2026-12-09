package com.martialartssystem.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

/**
 * Khởi tạo {@link S3Client} khi ứng dụng bật chế độ lưu trữ Cloud ({@code app.storage.provider=s3}).
 * Tương thích đồng thời Cloudflare R2, Supabase Storage S3 và MinIO.
 */
@Configuration
@EnableConfigurationProperties(S3StorageProperties.class)
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "s3")
public class S3StorageConfig {

    @Bean(destroyMethod = "close")
    public S3Client s3Client(S3StorageProperties properties) {
        String endpoint = requireNonBlank(properties.getEndpoint(), "app.storage.s3.endpoint");
        String accessKey = requireNonBlank(properties.getAccessKey(), "app.storage.s3.access-key");
        String secretKey = requireNonBlank(properties.getSecretKey(), "app.storage.s3.secret-key");
        String region = (properties.getRegion() == null || properties.getRegion().isBlank())
                ? "auto"
                : properties.getRegion().trim();

        return S3Client.builder()
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(properties.isPathStyleAccess())
                        .build())
                // Giữ tương thích tối đa với Cloudflare R2 & Supabase Storage S3 trên AWS SDK v2.30+
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .build();
    }

    private static String requireNonBlank(String value, String propertyName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Thiếu cấu hình bắt buộc cho Cloud Storage: " + propertyName);
        }
        return value.trim();
    }
}
