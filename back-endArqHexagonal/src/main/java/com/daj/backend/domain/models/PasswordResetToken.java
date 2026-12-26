package com.daj.backend.domain.models;

import java.time.LocalDateTime;

/** Se guarda la huella del codigo, no el codigo: quien lea la base de datos no puede usarlo. */
public record PasswordResetToken(Long userId, String tokenHash, LocalDateTime createdAt, LocalDateTime expiresAt) {
}
