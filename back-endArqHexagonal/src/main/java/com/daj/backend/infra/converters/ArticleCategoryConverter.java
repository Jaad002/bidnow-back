package com.daj.backend.infra.converters;

import com.daj.backend.domain.models.ArticleCategory;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** Permite usar la categoria en minusculas en la URL: /v1/articles/category/moda */
@Component
public class ArticleCategoryConverter implements Converter<String, ArticleCategory> {

    @Override
    public ArticleCategory convert(String source) {
        return ArticleCategory.valueOf(source.trim().toUpperCase(Locale.ROOT));
    }
}
