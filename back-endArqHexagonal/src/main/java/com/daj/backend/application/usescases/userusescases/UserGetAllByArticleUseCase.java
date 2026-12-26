package com.daj.backend.application.usescases.userusescases;

import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.in.UserGetAllByArticle;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class UserGetAllByArticleUseCase implements UserGetAllByArticle {
    private final UserRepository userRepository;
    @Override
    public List<User> apply(Long aLong) {
        return userRepository.getAllByArticleId(aLong);
    }
}
