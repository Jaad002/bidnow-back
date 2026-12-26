package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.ports.articleports.in.ArticleGetAllByCategory;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleGetByCategoryUseCase implements ArticleGetAllByCategory {

    private final ArticleRepository articleRepository;

    @Override
    public List<Article> apply(ArticleCategory category) {
        return articleRepository.findByCategory(category);
    }
}
