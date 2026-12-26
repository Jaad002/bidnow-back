package com.daj.backend.infra.repositories.mongorepositories.jparepositories;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import java.util.Optional;
import com.daj.backend.infra.entities.BidEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidJPARepository extends JpaRepository<BidEntity,Long> {
    @EntityGraph(attributePaths = {"user"})
    List<BidEntity> findByUser_Id(Long sellerId);
    List<BidEntity>findByArticle_Id(Long articleId);
    boolean existsByArticleIdAndUserId(Long articleId, Long userId);

    @Query("SELECT DISTINCT b.article.id FROM BidEntity b WHERE b.user.id = :userId"
            + " AND b.article.articleState = com.daj.backend.domain.models.ArticleState.ACTIVE ORDER BY b.article.id")
    List<Long> findOpenArticleIdsByUser(@Param("userId") Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM BidEntity b WHERE b.article.id = :articleId AND b.user.id = :userId")
    void deleteByArticleAndUser(@Param("articleId") Long articleId, @Param("userId") Long userId);

    Optional<BidEntity> findFirstByArticle_IdOrderByAmountDesc(Long articleId);
}
