package com.daj.backend.infratests.converterstest;

import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.infra.converters.ImageMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ImageMapperTest {

    private final ImageMapper mapper = new ImageMapper();

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0};
    private static final byte[] JPG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0};

    @Test
    @DisplayName("Reconoce los cuatro tipos de foto por su contenido")
    void shouldRecognizePhotosByTheirContent() {
        assertEquals("foto_perfil.jpg", map("foto_perfil.jpeg", JPG).getName());
        assertEquals("image/jpeg", map("foto_perfil.jpeg", JPG).getContentTipe());
        assertEquals("image/png", map("a.png", PNG).getContentTipe());
        assertEquals("a.gif", map("a.gif", "GIF89a...".getBytes()).getName());
        assertEquals("a.webp", map("a.webp", "RIFF1234WEBPVP8".getBytes()).getName());
    }

    @Test
    @DisplayName("El tipo lo decide el contenido, no el nombre que le ponga quien la sube")
    void shouldUseTheRealType() {
        assertEquals("foto.jpg", map("foto.png", JPG).getName());
        assertEquals("virus.png", map("virus.html", PNG).getName());
    }

    @Test
    @DisplayName("Una página web con nombre de foto se rechaza: podría atacar a otros usuarios")
    void shouldRejectFilesThatAreNotPhotos() {
        for (String content : new String[]{"<html><script>robar()</script>", "<svg onload=x>", "RIFF1234WAVE", "x"}) {
            assertThrows(BusinessRuleValidationException.class, () -> map("foto.png", content.getBytes()), content);
        }
    }

    @Test
    @DisplayName("Quita del nombre las carpetas y los caracteres raros")
    void shouldCleanTheFileName() {
        assertEquals("mi-foto--.png", map("..\\../mi foto ñ.PNG", PNG).getName());
        assertEquals("foto-png.png", map("foto.png.exe", PNG).getName());
        assertEquals("foto.png", map(".png", PNG).getName());
        assertEquals(84, map("a".repeat(300) + ".png", PNG).getName().length());
    }

    @Test
    @DisplayName("Si no se puede leer el archivo, falla")
    void shouldThrowException_WhenTheFileCannotBeRead() throws IOException {
        MultipartFile broken = mock(MultipartFile.class);
        when(broken.getBytes()).thenThrow(new IOException("Disco lleno o error de lectura"));

        assertThrows(IOException.class, () -> mapper.toDomain(broken));
    }

    private ImageData map(String name, byte[] content) {
        return mapper.toDomain(new MockMultipartFile("file", name, "image/png", content));
    }
}
