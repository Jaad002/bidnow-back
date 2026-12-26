package com.daj.backend.application.usescases.bidusescases;

import org.springframework.context.ApplicationEventPublisher;
import com.daj.backend.application.events.ArticleChanged;
import com.daj.backend.application.notifications.UserNotifier;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.in.BidCreate;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;


@AllArgsConstructor
@Service
public class BidCreateUseCase implements BidCreate {

    private final BidRepository bidRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final UserNotifier notifier;
    private final ApplicationEventPublisher events;


    @Override
    @Transactional
    public Bid apply(Bid bid) {

        Article article = findArticleOrThrow(bid.getArticuloId());
        validateBidRules(article, bid);
        Long previousWinnerId = article.getWinnerId();
        updateArticleState(bid);
        notifyPreviousWinnerIfExists(previousWinnerId, article, bid);
        Bid created = bidRepository.create(bid);
        events.publishEvent(new ArticleChanged(article.getId()));
        return created;
    }

    private Article findArticleOrThrow(Long articleId) {
        return articleRepository.getArticleForUpdate(articleId)
                .filter(article -> !article.isSellerBlocked())
                .orElseThrow(ArticleNotFoundException::new);
    }

    private void validateBidRules(Article article, Bid bid) {

        if (article.isClosed()) {
            throw new BusinessRuleValidationException("La subasta ya ha finalizado.");
        }
        if (article.getSellerId().equals(bid.getUsuarioId())) {
            throw new BusinessRuleValidationException("No puedes pujar por tu propio artículo.");
        }
        BigDecimal priceToBeat = getPriceToBeat(article);

        if (bid.getAmount().compareTo(priceToBeat) <= 0) {
            throw new BusinessRuleValidationException(
                    "La puja (" + bid.getAmount() + ") debe ser mayor a: " + priceToBeat
            );
        }
    }

    private BigDecimal getPriceToBeat(Article article) {
        return article.getCurrentPrice() != null
                ? article.getCurrentPrice()
                : article.getStartingPrice();
    }

    private void updateArticleState(Bid bid) {
        articleRepository.updatePriceAndWinner(
                bid.getArticuloId(),
                bid.getAmount(),
                bid.getUsuarioId()
        );
    }

    private void notifyPreviousWinnerIfExists(Long previousWinnerId, Article article, Bid newBid) {
        if (previousWinnerId == null || previousWinnerId.equals(newBid.getUsuarioId())) {
            return;
        }
        userRepository.getUser(previousWinnerId)
                .ifPresent(loser -> notifier.outbid(loser, article, newBid.getAmount()));
    }

}
