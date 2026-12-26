package com.daj.backend.domain.models;

import java.math.BigDecimal;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Notification {
    private Long id;
    private String recipientEmail;
    private String subject;
    private String body;
    private Long userId;
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    @Builder.Default
    private boolean sent = false;

    // Solo para escribir el correo: no se guardan en la base de datos.
    private String recipientName;
    private String articleTitle;
    private BigDecimal price;
    private String buttonText;
    /** Pagina de la web que abre el boton. */
    @ToString.Exclude
    private String path;
}