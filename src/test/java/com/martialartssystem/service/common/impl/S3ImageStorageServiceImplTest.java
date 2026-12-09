package com.martialartssystem.service.common.impl;

import com.martialartssystem.config.S3StorageProperties;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.service.common.ImageUploadValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class S3ImageStorageServiceImplTest {

    @Mock
    private S3Client s3Client;

    private S3ImageStorageServiceImpl storageService;

    @BeforeEach
    void setUp() {
        S3StorageProperties properties = new S3StorageProperties();
        properties.setBucket("lacviet-media");
        properties.setPublicBaseUrl("https://pub-demo.r2.dev/");
        properties.setKeyPrefix("uploads");

        storageService = new S3ImageStorageServiceImpl(s3Client, properties, new ImageUploadValidator());
    }

    @Test
    void storeImageUploadsValidRasterImageAndReturnsPublicCdnUrl() {
        MockMultipartFile file = new MockMultipartFile(
                "avatar",
                "portrait.png",
                "image/png",
                new byte[]{1, 2, 3, 4}
        );

        String url = storageService.storeImage(file, "instructors", "hlv-1");

        ArgumentCaptor<PutObjectRequest> requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(requestCaptor.capture(), any(RequestBody.class));

        PutObjectRequest captured = requestCaptor.getValue();
        assertThat(captured.bucket()).isEqualTo("lacviet-media");
        assertThat(captured.key()).matches("^uploads/instructors/hlv-1-[0-9a-f]{32}\\.png$");
        assertThat(captured.contentType()).isEqualTo("image/png");
        assertThat(captured.cacheControl()).contains("max-age=31536000");
        assertThat(url).isEqualTo("https://pub-demo.r2.dev/" + captured.key());
    }

    @Test
    void storeImageRejectsSvgToPreventStoredXss() {
        MockMultipartFile svg = new MockMultipartFile(
                "file",
                "evil.svg",
                "image/svg+xml",
                "<svg onload='alert(1)'/>".getBytes()
        );

        assertThatThrownBy(() -> storageService.storeImage(svg, "avatars", "user-1"))
                .isInstanceOf(BusinessRuleException.class);
        verify(s3Client, never()).putObject(any(PutObjectRequest.class), any(RequestBody.class));
    }

    @Test
    void deleteManagedImageDeletesOnlyKeysInsideManagedPrefix() {
        storageService.deleteManagedImage("https://pub-demo.r2.dev/uploads/avatars/user-1-abc.png");

        ArgumentCaptor<DeleteObjectRequest> deleteCaptor = ArgumentCaptor.forClass(DeleteObjectRequest.class);
        verify(s3Client).deleteObject(deleteCaptor.capture());
        assertThat(deleteCaptor.getValue().bucket()).isEqualTo("lacviet-media");
        assertThat(deleteCaptor.getValue().key()).isEqualTo("uploads/avatars/user-1-abc.png");
    }

    @Test
    void deleteManagedImageIgnoresStaticModelsAndLocalUrls() {
        storageService.deleteManagedImage("https://pub-demo.r2.dev/models/martial-arts/tkd.glb");
        storageService.deleteManagedImage("/uploads/avatars/local-file.png");
        storageService.deleteManagedImage("https://other-host.com/uploads/avatars/x.png");

        verify(s3Client, never()).deleteObject(any(DeleteObjectRequest.class));
    }
}
