package com.daj.backend.infra.converters;

import java.nio.charset.StandardCharsets;
import java.io.ByteArrayInputStream;
import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.ImageData;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class ImageMapper {

    private static final int MAX_NAME = 80;

    @SneakyThrows
    public ImageData toDomain(MultipartFile file){
        // Sin foto: el navegador puede no mandar el campo o mandarlo vacio.
        if (file == null || file.isEmpty()) {
            return null;
        }
        byte[] content = file.getBytes();
        String type = realType(content);
        return ImageData.builder()
                .name(safeName(file.getOriginalFilename()) + "." + type)
                .contentTipe("jpg".equals(type) ? "image/jpeg" : "image/" + type)
                .content(new ByteArrayInputStream(content))
                .build();
    }

    /**
     * Mira los primeros bytes, que dicen lo que es de verdad: el nombre y el tipo los escribe quien la sube.
     * Una pagina .html o un .svg subidos como foto podrian ejecutar codigo en el navegador de otros.
     */
    private static String realType(byte[] content) {
        String start = new String(content, 0, Math.min(content.length, 12), StandardCharsets.ISO_8859_1);
        if (start.startsWith("\u00FF\u00D8\u00FF")) {
            return "jpg";
        }
        if (start.startsWith("\u0089PNG\r\n\u001A\n")) {
            return "png";
        }
        if (start.startsWith("GIF87a") || start.startsWith("GIF89a")) {
            return "gif";
        }
        if (start.startsWith("RIFF") && start.endsWith("WEBP")) {
            return "webp";
        }
        throw new BusinessRuleValidationException("La foto tiene que ser JPG, PNG, WEBP o GIF.");
    }

    /** El nombre sin carpetas, sin extension y sin caracteres raros. */
    private static String safeName(String original) {
        String name = original == null ? "" : original.replaceAll(".*[/\\\\]", "")
                .replaceFirst("\\.[^.]*$", "").replaceAll("[^A-Za-z0-9_-]", "-");
        return name.isEmpty() ? "foto" : name.substring(Math.max(0, name.length() - MAX_NAME));
    }
}
