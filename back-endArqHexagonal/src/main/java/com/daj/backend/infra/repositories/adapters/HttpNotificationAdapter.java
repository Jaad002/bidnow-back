package com.daj.backend.infra.repositories.adapters;

import java.util.Locale;
import java.math.BigDecimal;
import com.daj.backend.domain.models.Notification;
import com.daj.backend.domain.ports.notificationports.out.EmailSenderPortOut;
import com.daj.backend.infra.dto.emaildto.SendGridRequest;
import com.daj.backend.infra.repositories.external.EmailClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
@RequiredArgsConstructor
@Slf4j
public class HttpNotificationAdapter implements EmailSenderPortOut {

    private final TemplateEngine templateEngine;
    private final EmailClient emailClient;
    @Value("${app.email-provider.from}")
    private String senderEmail;
    /** Si hay varias separadas por comas, los enlaces usan la primera. */
    @Value("${app.cors.allowed-origins}")
    private String frontendUrl;

    @Override
    public boolean send(Notification notification) {
        try {
            log.info("Enviando email vía Feign a: {}", notification.getRecipientEmail());
            Context context = new Context();
            context.setVariable("titulo", notification.getSubject());
            context.setVariable("usuario", notification.getRecipientName());
            context.setVariable("mensaje", notification.getBody());
            context.setVariable("articulo", notification.getArticleTitle());
            context.setVariable("precio", formatPrice(notification.getPrice()));
            context.setVariable("boton", notification.getButtonText());
            context.setVariable("enlace", frontendUrl.split(",")[0].trim() + notification.getPath());

            String htmlContent = templateEngine.process("email-notification", context);

            SendGridRequest request = SendGridRequest.create(
                    senderEmail,
                    notification.getRecipientEmail(),
                    notification.getSubject(),
                    htmlContent
            );

            emailClient.sendEmail(request);

            log.info("Email aceptado por la API externa.");
            return true;

        } catch (Exception e) {
            log.error("Error en Feign Client al enviar email: {}", e.getMessage());
            return false;
        }
    }

    private static String formatPrice(BigDecimal price) {
        return price == null ? null : String.format(Locale.forLanguageTag("es-ES"), "%,.2f €", price);
    }

}