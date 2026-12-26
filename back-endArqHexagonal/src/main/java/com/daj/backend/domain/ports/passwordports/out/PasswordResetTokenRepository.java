package com.daj.backend.domain.ports.passwordports.out;

import com.daj.backend.domain.models.PasswordResetToken;

import java.util.Optional;

public interface PasswordResetTokenRepository {
    void save(PasswordResetToken token);
    Optional<PasswordResetToken> findByHash(String tokenHash);
    Optional<PasswordResetToken> findByUser(Long userId);
    void deleteByUser(Long userId);
}
