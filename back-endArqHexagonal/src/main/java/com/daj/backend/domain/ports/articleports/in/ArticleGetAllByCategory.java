package com.daj.backend.domain.ports.articleports.in;

import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleCategory;

import java.util.List;
import java.util.function.Function;

public interface ArticleGetAllByCategory extends Function<ArticleCategory, List<Article>> {
}
