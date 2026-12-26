package com.daj.backend.infra.dto.userdto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Con quién hay que acordar la entrega")
public record ContactResponse(String username, String email) {
}
