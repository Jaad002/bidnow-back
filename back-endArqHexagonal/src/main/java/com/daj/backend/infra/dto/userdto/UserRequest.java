package com.daj.backend.infra.dto.userdto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UserRequest {

    @Schema(description = "Nombre de usuario único", example = "juan_99")
    @NotBlank(message = "El nombre de usuario no puede estar vacío")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9áéíóúüñçÁÉÍÓÚÜÑÇ._-]+$", message = "El nombre solo puede contener letras, números, puntos, guiones bajos y guiones")
    private String username;

    @Schema(description = "Correo electrónico válido", example = "juan@bitnow.com")
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido (ej: usuario@dominio.com)")
    private String email;

    @Schema(description = "Contraseña segura (Mínimo 8 caracteres, 1 mayúscula, 1 número)", example = "Pass1234!")
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = PasswordRules.MIN, max = PasswordRules.MAX, message = PasswordRules.SIZE_MESSAGE)
    @Pattern(regexp = PasswordRules.PATTERN, message = PasswordRules.PATTERN_MESSAGE)
    private String password;

    @Schema(description = "URL de la foto de perfil (Opcional)", example = "https://miservidor.com/images/foto.jpg")
    @URL(message = "La foto de perfil debe ser una URL válida")
    private String profilePhotoUrl;
}