package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import com.daj.backend.infra.config.StorageProperties;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@AllArgsConstructor
@Component
@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)
public class FileSystemStorageAdapter implements ImageRepository {

    private final StorageProperties properties;

    @Override
    @SneakyThrows
    public String save(ImageData imageData) {
        String fileName = UUID.randomUUID() + "_" + imageData.getName();
        Path targetFolder = Paths.get(properties.getUploadDir());
        if (!Files.exists(targetFolder)) {
            Files.createDirectories(targetFolder);
        }
        Path fullPath = targetFolder.resolve(fileName);
        Files.copy(imageData.getContent(), fullPath, StandardCopyOption.REPLACE_EXISTING);
        return properties.getBaseUrl() + "/images/" + fileName;
    }

    @Override
    @SneakyThrows
    public void delete(String url) {
        String prefix = properties.getBaseUrl() + "/images/";
        if (url == null || !url.startsWith(prefix)) {
            return;
        }
        Path folder = Paths.get(properties.getUploadDir()).toAbsolutePath().normalize();
        Path photo = folder.resolve(url.substring(prefix.length())).normalize();
        if (photo.startsWith(folder)) { // nunca fuera de la carpeta de fotos
            Files.deleteIfExists(photo);
        }
    }
}
