package com.daj.backend.domain.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Un articulo en el que ha pujado el usuario, con su puja mas alta. */
public record MyBid(Article article, BigDecimal amount, LocalDateTime bidDate) {
}
