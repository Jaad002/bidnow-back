package com.daj.backend.domain.ports.articleports.in;

import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ImageData;

import java.util.function.BiFunction;

public interface ArticleCreate extends BiFunction<Article, ImageData, Article> {
}
