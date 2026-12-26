package com.daj.backend.infratests.repositoriestest;

import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.infra.config.StorageProperties;
import com.daj.backend.infra.repositories.adapters.S3StorageAdapter;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.ByteArrayInputStream;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class S3StorageAdapterTest {

    @Test
    @SuppressWarnings("unchecked")
    void uploadsImageAndReturnsPublicUrl() {
        StorageProperties properties = new StorageProperties();
        properties.setBaseUrl("https://bidnow.test");
        properties.setBucket("fotos");
        S3Client s3 = mock(S3Client.class);
        ImageData image = mock(ImageData.class);
        org.mockito.Mockito.when(image.getName()).thenReturn("ps5.png");
        org.mockito.Mockito.when(image.getContent()).thenReturn(new ByteArrayInputStream(new byte[]{1, 2}));

        String url = new S3StorageAdapter(properties, s3).save(image);

        ArgumentCaptor<Consumer<PutObjectRequest.Builder>> captor = ArgumentCaptor.forClass(Consumer.class);
        verify(s3).putObject(captor.capture(), any(RequestBody.class));
        PutObjectRequest.Builder builder = PutObjectRequest.builder();
        captor.getValue().accept(builder);
        PutObjectRequest request = builder.build();
        assertThat(request.bucket()).isEqualTo("fotos");
        assertThat(request.contentType()).isEqualTo("image/png");
        assertThat(url).isEqualTo("https://bidnow.test/" + request.key()).endsWith("_ps5.png");
    }

    @Test
    @SuppressWarnings("unchecked")
    void deletesOnlyItsOwnPhotos() {
        StorageProperties properties = new StorageProperties();
        properties.setBaseUrl("https://bidnow.test");
        properties.setBucket("fotos");
        S3Client s3 = mock(S3Client.class);
        S3StorageAdapter storage = new S3StorageAdapter(properties, s3);

        storage.delete(null);
        storage.delete("https://otra.web/images/ps5.png");
        storage.delete("https://bidnow.test/images/ps5.png");

        ArgumentCaptor<Consumer<DeleteObjectRequest.Builder>> captor = ArgumentCaptor.forClass(Consumer.class);
        verify(s3).deleteObject(captor.capture()); // una sola vez
        DeleteObjectRequest.Builder builder = DeleteObjectRequest.builder();
        captor.getValue().accept(builder);
        assertThat(builder.build().bucket()).isEqualTo("fotos");
        assertThat(builder.build().key()).isEqualTo("images/ps5.png");
    }
}
