package com.daj.backend.infra.dto.admindto;

import com.daj.backend.domain.models.Role;
import com.daj.backend.domain.models.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Datos de un usuario que solo ve un administrador")
public record AdminUserResponse(Long id, String username, String email, String profilePhotoUrl, Role role,
                                boolean blocked, LocalDateTime registrationDate) {

    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getProfilePhotoUrl(),
                user.getRole(), user.isBlocked(), user.getRegistrationDate());
    }
}
