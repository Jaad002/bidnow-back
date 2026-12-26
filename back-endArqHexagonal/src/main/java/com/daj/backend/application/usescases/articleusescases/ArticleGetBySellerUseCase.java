package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.in.ArticleGetAllBySeller;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleGetBySellerUseCase implements ArticleGetAllBySeller {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    @Override
    public List<Article> apply(Long sellerId) {

        userRepository.getUser(sellerId)
                .orElseThrow(() -> new UserNotFoundException(sellerId));

        return articleRepository.findBySeller(sellerId);
    }
}