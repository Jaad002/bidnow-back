package com.daj.backend.infra.dto.biddto;


import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.math.BigDecimal;


@Getter
@Setter
@ToString
@AllArgsConstructor
public class BidRequest {

    @NotNull(message = "El monto de la puja no puede ser nulo.")
    @Positive(message = "La puja debe ser mayor que cero")
    @Digits(integer = 9, fraction = 2, message = "La puja puede tener como mucho dos decimales")
    private BigDecimal amount;

    @NotNull(message = "El ID del artículo es obligatorio.")
    private Long articuloId;

    private Long usuarioId;
}