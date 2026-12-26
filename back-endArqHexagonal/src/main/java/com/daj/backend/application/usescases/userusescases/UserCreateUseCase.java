package com.daj.backend.application.usescases.userusescases;

import com.daj.backend.domain.exceptions.EmailAlreadyExistsException;
import com.daj.backend.domain.exceptions.UsernameAlreadyExistsException;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.in.UserCreate;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class UserCreateUseCase implements UserCreate {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public User apply(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new UsernameAlreadyExistsException(user.getUsername());
        }
        String hashPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashPassword);

        return userRepository.create(user);
    }
}
