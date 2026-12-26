package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.in.ArticleSearch;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleSearchUseCase implements ArticleSearch {

    private final ArticleRepository articleRepository;

    @Override
    public List<Article> apply(String text) {
        // Un texto vacio coincidiria con todos los articulos.
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return articleRepository.search(text.trim());
    }
}
