package com.daj.backend.domain.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Builder
public class Bid {

    private Long id;
    private BigDecimal amount;
    @Builder.Default
    private LocalDateTime bid_date = LocalDateTime.now();
    private Long articuloId;
    private Long usuarioId;

}
