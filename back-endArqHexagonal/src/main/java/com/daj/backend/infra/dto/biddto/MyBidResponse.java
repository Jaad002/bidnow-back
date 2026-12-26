package com.daj.backend.infra.dto.biddto;

import com.daj.backend.infra.dto.articledto.response.ArticleResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Un artículo en el que has pujado, con tu puja más alta")
public record MyBidResponse(ArticleResponse article, BigDecimal amount, LocalDateTime bidDate) {
}
