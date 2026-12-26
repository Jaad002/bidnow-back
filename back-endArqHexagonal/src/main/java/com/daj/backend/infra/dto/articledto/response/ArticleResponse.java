package com.daj.backend.infra.dto.articledto.response;

import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.models.ArticleState;
import io.swagger.v3.oas.annotations.media.Schema; // <--- IMPORTANTE
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "Modelo de respuesta con la información pública de un artículo")
public class ArticleResponse {

    @Schema(description = "Identificador único del artículo en base de datos", example = "105")
    private Long id;

    @Schema(description = "Título o nombre del artículo", example = "PlayStation 5 Edición Digital")
    private String title;

    @Schema(description = "Detalles y estado del artículo", example = "Consola con poco uso, incluye un mando y caja original.")
    private String description;

    @Schema(description = "URL de la imagen del producto", example = "https://miservidor.com/images/ps5.jpg")
    private String image;

    @Schema(description = "Precio actual de la puja más alta", example = "450.50")
    private BigDecimal currentPrice;

    @Schema(description = "Precio base con el que inició la subasta", example = "300.00")
    private BigDecimal startingPrice;

    @Schema(description = "Categoría del artículo", example = "ELECTRONICA")
    private ArticleCategory category;

    @Schema(description = "Fecha y hora en la que finaliza la subasta", example = "2026-01-15T23:59:59")
    private LocalDateTime closingDate;

    @Schema(description = "Estado actual de la subasta (ACTIVE, CLOSED, etc.)", example = "ACTIVE")
    private ArticleState articleState;

    @Schema(description = "ID del usuario vendedor", example = "50")
    private Long sellerId;

    @Schema(description = "ID del usuario que va ganando la subasta (puede ser null si nadie ha pujado)", example = "88")
    private Long winnerId;

    @Schema(description = "Nombre del vendedor", example = "juan_99")
    private String sellerName;

    @Schema(description = "Foto del vendedor", example = "https://miservidor.com/images/juan.jpg")
    private String sellerPhotoUrl;

    @Schema(description = "Nombre de quien va ganando", example = "ana")
    private String winnerName;

    @Schema(description = "Número de pujas", example = "7")
    private Integer bidsCount;

    @Schema(description = "Fecha de publicación", example = "2026-01-01T10:00:00")
    private LocalDateTime publicationDate;
}