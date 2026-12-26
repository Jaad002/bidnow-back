package com.daj.backend.application.usescases.passwordusescases;

import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.passwordports.in.PasswordChange;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PasswordChangeUseCase implements PasswordChange {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void apply(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.getUser(userId).orElseThrow(() -> new UserNotFoundException(userId));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BusinessRuleValidationException("La contraseña actual no es correcta.");
        }
        userRepository.updatePassword(userId, passwordEncoder.encode(newPassword));
    }
}
