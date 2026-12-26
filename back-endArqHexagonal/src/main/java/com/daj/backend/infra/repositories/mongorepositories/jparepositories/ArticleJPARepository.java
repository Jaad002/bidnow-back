package com.daj.backend.infra.repositories.mongorepositories.jparepositories;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.time.LocalDateTime;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.infra.entities.ArticleEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ArticleJPARepository extends JpaRepository<ArticleEntity, Long> {
    // Traen vendedor y ganador en la misma consulta, en vez de una consulta mas por articulo.
    @Override
    @EntityGraph(attributePaths = {"seller", "winner"})
    Optional<ArticleEntity> findById(Long id);

    @EntityGraph(attributePaths = {"seller", "winner"})
    Page<ArticleEntity> findBySellerBlockedFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"seller", "winner"})
    Page<ArticleEntity> findByArticleStateAndSellerBlockedFalse(ArticleState state, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM ArticleEntity a WHERE a.id = :id")
    Optional<ArticleEntity> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT a.id FROM ArticleEntity a WHERE a.articleState = com.daj.backend.domain.models.ArticleState.ACTIVE"
            + " AND a.closingDate <= :now")
    List<Long> findExpiredIds(@Param("now") LocalDateTime now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE ArticleEntity a SET a.articleState = com.daj.backend.domain.models.ArticleState.FINALIZED"
            + " WHERE a.id = :id AND a.articleState = com.daj.backend.domain.models.ArticleState.ACTIVE")
    int closeIfActive(@Param("id") Long id);

    @EntityGraph(attributePaths = {"seller", "winner"})
    List<ArticleEntity> findBySellerId(Long sellerId);

    @Modifying
    @Transactional
    @Query("UPDATE ArticleEntity a SET a.currentPrice = :price, a.winner.id = :winnerId WHERE a.id = :id")
    void updatePriceAndWinner(@Param("id") Long id,
                              @Param("price") BigDecimal price,
                              @Param("winnerId") Long winnerId);

    @EntityGraph(attributePaths = {"seller", "winner"})
    List<ArticleEntity> findByIdIn(List<Long> ids);

    @EntityGraph(attributePaths = {"seller", "winner"})
    List<ArticleEntity> findByCategoryOrderByClosingDateAsc(ArticleCategory category);

    // Spring genera la consulta a partir del nombre y escapa los comodines % y _ del texto.
    @EntityGraph(attributePaths = {"seller", "winner"})
    List<ArticleEntity> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByClosingDateAsc(
            String title, String description);
}
