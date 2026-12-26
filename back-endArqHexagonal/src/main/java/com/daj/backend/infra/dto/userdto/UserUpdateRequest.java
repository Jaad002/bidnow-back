package com.daj.backend.infra.dto.userdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {

    @Schema(description = "Nuevo nombre de usuario (Opcional)", example = "juan_pro_99")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9áéíóúüñçÁÉÍÓÚÜÑÇ._-]+$", message = "El nombre solo puede contener letras, números, puntos, guiones bajos y guiones")
    private String username;

    @Schema(description = "Nuevo email (Opcional)", example = "nuevo@email.com")
    @Email(message = "El formato del email no es válido (ej: usuario@dominio.com)")
    private String email;

    @Schema(description = "Nueva foto de perfil (Opcional)")
    private MultipartFile imageFile;
}