package com.daj.backend.domain.ports.articleports.in;

import com.daj.backend.domain.models.Article;

import java.util.function.BiFunction;

public interface ArticlePatch extends BiFunction<Long,Article, Article> {
}
