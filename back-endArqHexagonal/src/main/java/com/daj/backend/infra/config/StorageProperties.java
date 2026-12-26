package com.daj.backend.infra.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    // Spring buscará automáticamente 'app.storage.base-url'
    private String baseUrl;

    // Spring buscará 'app.storage.upload-dir'
    private String uploadDir;

    // Solo con app.storage.type=s3
    private String bucket;
}