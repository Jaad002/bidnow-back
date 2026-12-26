package com.daj.backend.infra.dto.articledto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import com.daj.backend.domain.models.ArticleCategory;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
@AllArgsConstructor
public class ArticleRequest {
    @Schema(description = "Nombre completo del artículo", example = "Balon de fútbol")
    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 100, message = "El nombre puede tener como mucho 100 caracteres")
    private String title;
    @Size(max = 2000, message = "La descripción puede tener como mucho 2000 caracteres")
    private String description;
    @NotNull(message = "La imagen es obligatoria para crear un artículo")
    private MultipartFile imageFile;
    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que cero")
    @Digits(integer = 9, fraction = 2, message = "El precio puede tener como mucho dos decimales")
    private BigDecimal startingPrice;
    @NotNull(message = "La fecha final de la subasta es obligatoria")
    private LocalDateTime closingDate;
    @NotNull(message = "La categoria es obligatoria")
    private ArticleCategory category;







}