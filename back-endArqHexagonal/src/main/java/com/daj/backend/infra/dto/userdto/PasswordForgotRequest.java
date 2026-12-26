package com.daj.backend.infra.dto.userdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PasswordForgotRequest(
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El formato del email no es válido (ej: usuario@dominio.com)")
        String email) {
}
