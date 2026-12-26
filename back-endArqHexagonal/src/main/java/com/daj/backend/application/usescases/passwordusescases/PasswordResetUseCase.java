package com.daj.backend.application.usescases.passwordusescases;

import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.PasswordResetToken;
import com.daj.backend.domain.ports.passwordports.in.PasswordReset;
import com.daj.backend.domain.ports.passwordports.out.PasswordResetTokenRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PasswordResetUseCase implements PasswordReset {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void apply(String token, String newPassword) {
        PasswordResetToken saved = tokenRepository.findByHash(ResetTokens.hash(token))
                .filter(found -> found.expiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new BusinessRuleValidationException(
                        "El enlace no es válido o ha caducado. Pide uno nuevo."));
        userRepository.updatePassword(saved.userId(), passwordEncoder.encode(newPassword));
        tokenRepository.deleteByUser(saved.userId());
    }
}
