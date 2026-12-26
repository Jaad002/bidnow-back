package com.daj.backend.infra.dto.biddto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BidResponse {

    private Long id;
    private BigDecimal amount;
    private LocalDateTime bid_date;
    private Long articuloId;
    private Long usuarioId;
    private String username;
    private String profilePhotoUrl;
}
