package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.ports.articleports.in.ArticleGetAll;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class ArticleGetAllUseCase implements ArticleGetAll {

    private static final int MAX_SIZE = 100;

    private final ArticleRepository articleRepository;

    @Override
    public PageResult<Article> apply(ArticleState state, int page, int size) {
        return articleRepository.getPage(state, Math.max(page, 0), Math.clamp(size, 1, MAX_SIZE));
    }
}
