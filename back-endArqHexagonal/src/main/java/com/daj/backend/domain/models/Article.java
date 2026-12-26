package com.daj.backend.domain.models;

import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Builder
public class Article {

    private Long id;
    private String title;
    private String description;
    private String image;
    private BigDecimal startingPrice;
    private BigDecimal currentPrice;
    @Builder.Default
    private ArticleCategory category = ArticleCategory.GENERAL;
    @Builder.Default
    private LocalDateTime publicationDate = LocalDateTime.now();
    private LocalDateTime closingDate;
    @Builder.Default
    private ArticleState articleState = ArticleState.ACTIVE;
    private Long sellerId;
    private Long winnerId;

    // Solo de lectura: salen de otras tablas para no tener que pedirlos aparte.
    private String sellerName;
    private String sellerPhotoUrl;
    private String winnerName;
    private Integer bidsCount;
    /** El vendedor esta bloqueado: el articulo no se ensena ni admite pujas. */
    private boolean sellerBlocked;

    /** Cerrada por el proceso automatico, o con la fecha ya pasada aunque aun no haya corrido. */
    public boolean isClosed() {
        return articleState == ArticleState.FINALIZED
                || (closingDate != null && !closingDate.isAfter(LocalDateTime.now()));
    }

    public boolean hasBids() {
        return winnerId != null;
    }

    /** Las reglas para editar: nadie que ya ha pujado puede encontrarse otra subasta distinta. */
    public void checkCanChangeTo(Article changes) {
        if (isClosed()) {
            throw new BusinessRuleValidationException("La subasta ya ha finalizado y no se puede editar.");
        }
        checkClosingDate(changes.getClosingDate());
        if (changes.getStartingPrice() != null && changes.getStartingPrice().signum() <= 0) {
            throw new BusinessRuleValidationException("El precio debe ser mayor que cero.");
        }
        if (!hasBids()) {
            return;
        }
        if (changes.getStartingPrice() != null && changes.getStartingPrice().compareTo(startingPrice) != 0) {
            throw new BusinessRuleValidationException("Ya hay pujas: el precio inicial no se puede cambiar.");
        }
        if (changes.getClosingDate() != null && changes.getClosingDate().isBefore(closingDate)) {
            throw new BusinessRuleValidationException("Ya hay pujas: el cierre no se puede adelantar.");
        }
    }

    public static void checkClosingDate(LocalDateTime date) {
        LocalDateTime now = LocalDateTime.now();
        if (date != null && (!date.isAfter(now) || date.isAfter(now.plusYears(1)))) {
            throw new BusinessRuleValidationException(
                    "La subasta tiene que cerrar en el futuro y, como mucho, dentro de un año.");
        }
    }

}
