package com.daj.backend.application.usescases.userusescases;

import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.in.UserGet;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class UserGetUseCase implements UserGet {

    private final UserRepository userRepository;

    @Override
    public User apply(Long aLong) {
        return userRepository.getUser(aLong)
                .orElseThrow(() -> new UserNotFoundException(aLong));
    }
}
