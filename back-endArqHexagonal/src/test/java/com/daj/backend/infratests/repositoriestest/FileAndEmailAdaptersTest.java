package com.daj.backend.infratests.repositoriestest;

import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.spring6.SpringTemplateEngine;
import java.math.BigDecimal;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.models.Notification;
import com.daj.backend.infra.config.StorageProperties;
import com.daj.backend.infra.dto.emaildto.SendGridRequest;
import com.daj.backend.infra.repositories.adapters.FileSystemStorageAdapter;
import com.daj.backend.infra.repositories.adapters.HttpNotificationAdapter;
import com.daj.backend.infra.repositories.external.EmailClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileAndEmailAdaptersTest {

    @Mock private EmailClient emailClient;
    @Mock private TemplateEngine templateEngine;
    private HttpNotificationAdapter email;

    @BeforeEach
    void setUp() {
        email = new HttpNotificationAdapter(templateEngine, emailClient);
        ReflectionTestUtils.setField(email, "senderEmail", "bidnow@test.com");
        ReflectionTestUtils.setField(email, "frontendUrl", "https://bidnow.test,http://localhost:5173");
        lenient().when(templateEngine.process(eq("email-notification"), any(Context.class))).thenReturn("<p>hola</p>");
    }

    @Test
    void imageIsWrittenToANewFolderAndItsUrlReturned(@TempDir Path dir) throws Exception {
        StorageProperties properties = new StorageProperties();
        properties.setUploadDir(dir.resolve("nueva").toString());
        properties.setBaseUrl("http://host");

        String url = new FileSystemStorageAdapter(properties).save(ImageData.builder().name("foto.png")
                .content(new ByteArrayInputStream(new byte[]{1, 2, 3})).build());

        assertThat(url).startsWith("http://host/images/").endsWith("_foto.png");
        Path file = dir.resolve("nueva").resolve(url.substring(url.lastIndexOf('/') + 1));
        assertThat(Files.readAllBytes(file)).containsExactly(1, 2, 3);
    }

    @Test
    void deletesOnlyPhotosFromItsOwnFolder(@TempDir Path dir) throws Exception {
        StorageProperties properties = new StorageProperties();
        properties.setUploadDir(dir.resolve("fotos").toString());
        properties.setBaseUrl("http://host");
        FileSystemStorageAdapter storage = new FileSystemStorageAdapter(properties);
        Path outside = Files.writeString(dir.resolve("importante.txt"), "no me borres");
        String url = storage.save(ImageData.builder().name("foto.png")
                .content(new ByteArrayInputStream(new byte[]{1})).build());

        for (String other : new String[]{null, "https://otra.web/images/foto.png", "http://host/images/../importante.txt"}) {
            storage.delete(other);
        }
        assertThat(outside).exists();
        assertThat(dir.resolve("fotos")).isDirectoryContaining("glob:**_foto.png");

        storage.delete(url);
        storage.delete(url); // repetirlo no falla
        assertThat(dir.resolve("fotos")).isEmptyDirectory();
    }

    @Test
    void emailIsSentWithTheRenderedTemplate() {
        assertThat(email.send(notification())).isTrue();

        ArgumentCaptor<SendGridRequest> sent = ArgumentCaptor.forClass(SendGridRequest.class);
        verify(emailClient).sendEmail(sent.capture());
        assertThat(sent.getValue())
                .isEqualTo(SendGridRequest.create("bidnow@test.com", "ana@test.com", "Superado", "<p>hola</p>"));
    }

    @Test
    void aFailingEmailProviderDoesNotBreakTheBid() {
        doThrow(new IllegalStateException("caido")).when(emailClient).sendEmail(any());
        assertThat(email.send(notification())).isFalse();
    }

    /** Con la plantilla de verdad: los datos del aviso tienen que verse en el correo. */
    @Test
    void theEmailShowsTheMessageThePriceAndTheLink() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        HttpNotificationAdapter real = new HttpNotificationAdapter(engine, emailClient);
        ReflectionTestUtils.setField(real, "senderEmail", "bidnow@test.com");
        ReflectionTestUtils.setField(real, "frontendUrl", "https://bidnow.test,http://localhost:5173");

        assertThat(real.send(Notification.builder().recipientEmail("ana@test.com").recipientName("ana")
                .subject("¡Has ganado!").body("Escribe al vendedor").articleTitle("PS5")
                .price(new BigDecimal("1234.5")).buttonText("Ver el artículo").path("/auction/7").build())).isTrue();

        ArgumentCaptor<SendGridRequest> sent = ArgumentCaptor.forClass(SendGridRequest.class);
        verify(emailClient).sendEmail(sent.capture());
        assertThat(sent.getValue().content().get(0).value())
                .contains("ana", "Escribe al vendedor", "PS5", "1.234,50 €", "Ver el artículo",
                        "href=\"https://bidnow.test/auction/7\"");
    }

    private static Notification notification() {
        return Notification.builder().recipientEmail("ana@test.com").subject("Superado").body("20").build();
    }
}
