package com.daj.backend.application.usescases.adminusescases;

import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.adminports.in.UserSearch;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserSearchUseCase implements UserSearch {

    private static final int MAX_SIZE = 100;

    private final UserRepository userRepository;

    @Override
    public PageResult<User> apply(String text, int page, int size) {
        return userRepository.findPage(text == null ? "" : text.trim(),
                Math.max(page, 0), Math.clamp(size, 1, MAX_SIZE));
    }
}
