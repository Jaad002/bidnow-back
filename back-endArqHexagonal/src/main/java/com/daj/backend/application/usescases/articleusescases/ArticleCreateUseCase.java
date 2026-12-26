package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.ports.articleports.in.ArticleCreate;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@AllArgsConstructor
public class ArticleCreateUseCase implements ArticleCreate {

    private final ArticleRepository articleRepository;
    private final ImageRepository imageRepository;

    @Override
    @Transactional
    public Article apply(Article article, ImageData imageData) {
        if (imageData == null) {
            throw new BusinessRuleValidationException("La imagen es obligatoria para crear un artículo");
        }
        Article.checkClosingDate(article.getClosingDate());
        String url = imageRepository.save(imageData);
        article.setImage(url);
        return articleRepository.create(article);
    }

}
