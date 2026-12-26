package com.daj.backend.domain.ports.articleports.out;

import java.time.LocalDateTime;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.models.Article;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ArticleRepository {

    Optional<Article> getArticle(Long id);
    /** Lo reserva hasta terminar la operacion: dos pujas a la vez entran de una en una. */
    Optional<Article> getArticleForUpdate(Long id);
    PageResult<Article> getPage(ArticleState state, int page, int size);
    Article create(Article article);
    Void delete(Long id);
    Article update(Article article);
    Article patch(Article article);
    List<Article> findBySeller(Long sellerId);
    List<Article> findByCategory(ArticleCategory category);
    /** Busca el texto en el titulo o la descripcion, sin distinguir mayusculas. */
    List<Article> search(String text);
    void updatePriceAndWinner(Long articleId, BigDecimal newPrice, Long winnerId);
    List<Article> findAllArticlesByIds(List<Long> list);
    List<Long> findExpiredIds(LocalDateTime now);
    /** @return false si ya estaba cerrada */
    boolean closeIfActive(Long id);

}
