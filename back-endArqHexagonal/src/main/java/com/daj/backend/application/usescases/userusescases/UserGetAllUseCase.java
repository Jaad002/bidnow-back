package com.daj.backend.application.usescases.userusescases;

import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.in.UserGetAll;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class UserGetAllUseCase implements UserGetAll {

    private final UserRepository userRepository;

    @Override
    public List<User> get() {
        return userRepository.getAll();
    }
}
