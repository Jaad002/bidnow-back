package com.daj.backend.infra.dto.admindto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WithdrawRequest(
        @NotBlank(message = "Escribe el motivo")
        @Size(max = 300, message = "El motivo puede tener como mucho 300 caracteres")
        String reason) {
}
