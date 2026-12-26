package com.daj.backend.domain.ports.articleports.in;

import com.daj.backend.domain.models.Article;

import java.util.function.Function;

public interface ArticleGet extends Function<Long,Article> {
}
