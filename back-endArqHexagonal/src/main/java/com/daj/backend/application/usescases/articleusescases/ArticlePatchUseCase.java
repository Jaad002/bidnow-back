package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.in.ArticlePatch;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ArticlePatchUseCase implements ArticlePatch {

    private final ArticleRepository articleRepository;

    @Override
    public Article apply(Long aLong, Article article) {

        article.setId(aLong);
        articleRepository.getArticle(aLong).ifPresent(current -> current.checkCanChangeTo(article));
        return articleRepository.patch(article);

    }
}
