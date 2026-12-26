package com.daj.backend.application.usescases.articleusescases;

import org.springframework.context.ApplicationEventPublisher;
import com.daj.backend.application.events.ArticleChanged;
import com.daj.backend.application.notifications.UserNotifier;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.in.ArticleCloseExpired;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ArticleCloseExpiredUseCase implements ArticleCloseExpired {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final UserNotifier notifier;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional
    public int apply() {
        int closed = 0;
        for (Long id : articleRepository.findExpiredIds(LocalDateTime.now())) {
            // Con varias copias de la app, solo la que consigue cerrarla envia los avisos.
            if (articleRepository.closeIfActive(id)) {
                articleRepository.getArticle(id).ifPresent(this::notifyResult);
                events.publishEvent(new ArticleChanged(id));
                closed++;
            }
        }
        return closed;
    }

    private void notifyResult(Article article) {
        User seller = userRepository.getUser(article.getSellerId()).orElse(null);
        // A nadie se le da el contacto de un vendedor bloqueado.
        if (seller == null || seller.isBlocked()) {
            return;
        }
        if (article.getWinnerId() == null) {
            notifier.unsold(seller, article);
            return;
        }
        userRepository.getUser(article.getWinnerId()).ifPresent(winner -> {
            notifier.won(winner, seller, article);
            notifier.sold(seller, winner, article);
        });
    }
}
