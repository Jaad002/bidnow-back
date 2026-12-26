package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import com.daj.backend.infra.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;

import java.util.UUID;

/** Guarda las fotos en S3: los pods se pueden borrar sin perderlas. */
@RequiredArgsConstructor
@Component
@ConditionalOnProperty(name = "app.storage.type", havingValue = "s3")
public class S3StorageAdapter implements ImageRepository {

    private final StorageProperties properties;
    private final S3Client s3;

    @Override
    @SneakyThrows
    public String save(ImageData imageData) {
        String key = "images/" + UUID.randomUUID() + "_" + imageData.getName();
        byte[] content = imageData.getContent().readAllBytes();
        String type = MediaTypeFactory.getMediaType(imageData.getName())
                .orElse(MediaType.APPLICATION_OCTET_STREAM).toString();
        s3.putObject(request -> request.bucket(properties.getBucket()).key(key).contentType(type),
                RequestBody.fromBytes(content));
        return properties.getBaseUrl() + "/" + key;
    }

    @Override
    public void delete(String url) {
        String prefix = properties.getBaseUrl() + "/";
        if (url == null || !url.startsWith(prefix + "images/")) {
            return;
        }
        s3.deleteObject(request -> request.bucket(properties.getBucket()).key(url.substring(prefix.length())));
    }
}
