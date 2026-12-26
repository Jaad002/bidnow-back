package com.daj.backend.domain.ports.articleports.in;

import com.daj.backend.domain.models.Article;
import java.util.List;
import java.util.function.Function;

public interface ArticleGetAllBySeller extends Function<Long,List<Article>> {
}
