package com.daj.backend.domain.ports.articleports.in;

import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.PageResult;

public interface ArticleGetAll {
    /** @param state filtra por estado; null los devuelve todos */
    PageResult<Article> apply(ArticleState state, int page, int size);
}
