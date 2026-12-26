package com.daj.backend.application.usescases.adminusescases;

import com.daj.backend.application.events.PhotoDiscarded;
import com.daj.backend.application.notifications.UserNotifier;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.adminports.in.ArticleWithdraw;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Borra un anuncio, tenga pujas o no, y avisa al vendedor y a quien iba ganando. */
@Service
@RequiredArgsConstructor
public class ArticleWithdrawUseCase implements ArticleWithdraw {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final UserNotifier notifier;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional
    public void apply(Long articleId, String reason) {
        Article article = articleRepository.getArticleForUpdate(articleId).orElseThrow(ArticleNotFoundException::new);
        userRepository.getUser(article.getSellerId())
                .ifPresent(seller -> notifier.withdrawnForSeller(seller, article, reason));
        if (article.hasBids() && !article.isClosed()) {
            userRepository.getUser(article.getWinnerId())
                    .ifPresent(bidder -> notifier.withdrawnForBidder(bidder, article));
        }
        articleRepository.delete(articleId);
        events.publishEvent(new PhotoDiscarded(article.getImage()));
    }
}
