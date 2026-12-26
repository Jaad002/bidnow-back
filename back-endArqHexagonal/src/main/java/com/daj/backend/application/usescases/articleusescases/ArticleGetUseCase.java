package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.in.ArticleGet;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ArticleGetUseCase implements ArticleGet {

    private final ArticleRepository articleRepository;

    @Override
    public Article apply(Long aLong) {
        return articleRepository.getArticle(aLong)
                .filter(article -> !article.isSellerBlocked())
                .orElseThrow(ArticleNotFoundException::new);
    }

}
