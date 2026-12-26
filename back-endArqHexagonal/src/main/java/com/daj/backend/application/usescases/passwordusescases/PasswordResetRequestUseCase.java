package com.daj.backend.application.usescases.passwordusescases;

import com.daj.backend.application.notifications.UserNotifier;
import com.daj.backend.domain.models.PasswordResetToken;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.passwordports.in.PasswordResetRequest;
import com.daj.backend.domain.ports.passwordports.out.PasswordResetTokenRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PasswordResetRequestUseCase implements PasswordResetRequest {

    private static final int MINUTES_VALID = 30;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final UserNotifier notifier;

    @Override
    @Transactional
    public void apply(String email) {
        userRepository.findByEmail(email.trim()).ifPresent(this::sendLink);
    }

    private void sendLink(User user) {
        LocalDateTime now = LocalDateTime.now();
        // Un correo por minuto como mucho: nadie puede llenar el buzon de otra persona.
        boolean justAsked = tokenRepository.findByUser(user.getId())
                .filter(token -> token.createdAt().isAfter(now.minusMinutes(1))).isPresent();
        if (justAsked) {
            return;
        }
        String token = ResetTokens.random();
        tokenRepository.deleteByUser(user.getId());
        tokenRepository.save(new PasswordResetToken(
                user.getId(), ResetTokens.hash(token), now, now.plusMinutes(MINUTES_VALID)));
        notifier.passwordReset(user, token);
    }
}
