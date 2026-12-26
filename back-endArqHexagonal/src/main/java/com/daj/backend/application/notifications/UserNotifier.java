package com.daj.backend.application.notifications;

import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.Notification;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.notificationports.out.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Escribe los avisos. El correo sale despues, cuando los datos ya estan guardados. */
@Component
@RequiredArgsConstructor
public class UserNotifier {

    private final NotificationRepository notificationRepository;
    private final ApplicationEventPublisher eventPublisher;

    public void outbid(User loser, Article article, BigDecimal newPrice) {
        publish(about(article, loser)
                .subject("¡Te han superado en: " + article.getTitle() + "!")
                .body("Alguien ha pujado más que tú. Todavía estás a tiempo de recuperar el artículo.")
                .price(newPrice)
                .buttonText("Volver a pujar"));
    }

    public void won(User winner, User seller, Article article) {
        publish(about(article, winner)
                .subject("¡Has ganado: " + article.getTitle() + "!")
                .body("La subasta ha terminado y tu puja es la más alta. Escribe a " + seller.getUsername()
                        + " (" + seller.getEmail() + ") para acordar la entrega.")
                .price(article.getCurrentPrice())
                .buttonText("Ver el artículo"));
    }

    public void sold(User seller, User winner, Article article) {
        publish(about(article, seller)
                .subject("Vendido: " + article.getTitle())
                .body("Tu subasta ha terminado. Escribe a " + winner.getUsername()
                        + " (" + winner.getEmail() + ") para acordar la entrega.")
                .price(article.getCurrentPrice())
                .buttonText("Ver la subasta"));
    }

    public void unsold(User seller, Article article) {
        publish(about(article, seller)
                .subject("Tu subasta ha terminado sin pujas: " + article.getTitle())
                .body("Nadie ha pujado esta vez. Puedes publicarlo otra vez con un precio inicial más bajo.")
                .price(article.getStartingPrice())
                .buttonText("Ver mis artículos")
                .path("/my-listings"));
    }

    public void withdrawnForSeller(User seller, Article article, String reason) {
        publish(to(seller)
                .articleTitle(article.getTitle())
                .subject("Hemos retirado tu anuncio: " + article.getTitle())
                .body("Un administrador ha retirado tu anuncio. Motivo: " + reason)
                .buttonText("Ver mis artículos")
                .path("/my-listings"));
    }

    public void withdrawnForBidder(User bidder, Article article) {
        publish(to(bidder)
                .articleTitle(article.getTitle())
                .subject("Subasta cancelada: " + article.getTitle())
                .body("Ibas ganando, pero un administrador ha retirado este anuncio. Tu puja queda anulada: no tienes que pagar nada.")
                .buttonText("Ver otras subastas")
                .path("/"));
    }

    public void blocked(User user) {
        publish(to(user)
                .subject("Tu cuenta de BidNow está bloqueada")
                .body("Un administrador ha bloqueado tu cuenta. Tus artículos ya no se ven y tus pujas en subastas abiertas se han anulado. "
                        + "Si crees que es un error, responde a este correo.")
                .buttonText("Ir a BidNow")
                .path("/"));
    }

    /** El enlace secreto va en "path", que no se guarda en la base de datos. */
    public void passwordReset(User user, String token) {
        publish(to(user)
                .subject("Cambia tu contraseña de BidNow")
                .body("Has pedido una contraseña nueva. El enlace dura 30 minutos y solo sirve una vez. "
                        + "Si no has sido tú, ignora este correo: tu contraseña no cambia.")
                .buttonText("Elegir contraseña nueva")
                .path("/reset-password#" + token));
    }

    private static Notification.NotificationBuilder about(Article article, User user) {
        return to(user).articleTitle(article.getTitle()).path("/auction/" + article.getId());
    }

    private static Notification.NotificationBuilder to(User user) {
        return Notification.builder()
                .userId(user.getId())
                .recipientEmail(user.getEmail())
                .recipientName(user.getUsername());
    }

    private void publish(Notification.NotificationBuilder builder) {
        Notification notification = builder.build();
        // Con el id, al enviar el correo se actualiza este aviso en vez de crear otro.
        notification.setId(notificationRepository.save(notification).getId());
        eventPublisher.publishEvent(notification);
    }
}
