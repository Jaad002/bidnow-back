package com.daj.backend.domain.ports.bidports.out;


import com.daj.backend.domain.models.Bid;
import java.util.List;
import java.util.Optional;

public interface BidRepository {
    Optional<Bid> getBid(Long id);
    List<Bid> getAll();
    Bid create(Bid bid);
    Void delete(Long id);
    List<Bid> findByUser(Long userId);
    List<Bid>findByArticle(Long articleId);
    boolean existsByArticleIdAndUserId(Long articleId, Long userId);

    /** Subastas abiertas en las que ha pujado, siempre en el mismo orden. */
    List<Long> findOpenArticleIdsByUser(Long userId);

    void deleteByArticleAndUser(Long articleId, Long userId);

    Optional<Bid> findHighest(Long articleId);

}
