package com.daj.backend.infra.dto.userdto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {

    @Schema(description = "Identificador único del usuario", example = "1")
    private Long id;

    @Schema(description = "Nombre de usuario público", example = "juan_99")
    private String username;

    @Schema(description = "Correo electrónico", example = "juan@bitnow.com")
    private String email;

    @Schema(description = "URL de la foto de perfil", example = "http://localhost:8080/images/foto.jpg")
    private String profilePhotoUrl;

}