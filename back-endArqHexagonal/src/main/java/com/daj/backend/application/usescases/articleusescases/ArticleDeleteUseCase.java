package com.daj.backend.application.usescases.articleusescases;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.application.events.PhotoDiscarded;
import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.in.ArticleDelete;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class ArticleDeleteUseCase implements ArticleDelete {

    private final ArticleRepository articleRepository;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional
    public Void apply(Long aLong) {
        // Reservado: asi no puede entrar una puja entre la comprobacion y el borrado.
        Article article = articleRepository.getArticleForUpdate(aLong).orElseThrow(ArticleNotFoundException::new);
        if (article.hasBids()) {
            throw new BusinessRuleValidationException("Ya hay pujas: el artículo no se puede borrar.");
        }
        articleRepository.delete(aLong);
        events.publishEvent(new PhotoDiscarded(article.getImage()));
        return null;
    }
}
