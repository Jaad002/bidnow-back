package com.daj.backend.application.usescases.adminusescases;

import com.daj.backend.application.events.ArticleChanged;
import com.daj.backend.application.notifications.UserNotifier;
import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.models.Role;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.adminports.in.UserBlock;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Bloquear cierra la sesion y esconde sus articulos, que vuelven a verse si se desbloquea.
 * Sus pujas en subastas abiertas si se borran: si no, un precio falso impediria pujar a los demas.
 */
@Service
@RequiredArgsConstructor
public class UserBlockUseCase implements UserBlock {

    private final UserRepository userRepository;
    private final BidRepository bidRepository;
    private final ArticleRepository articleRepository;
    private final UserNotifier notifier;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional
    public void apply(Long userId, boolean blocked) {
        User user = userRepository.getUser(userId).orElseThrow(() -> new UserNotFoundException(userId));
        if (user.getRole() == Role.ADMIN) {
            throw new BusinessRuleValidationException("No se puede bloquear a un administrador.");
        }
        if (user.isBlocked() == blocked) {
            return;
        }
        userRepository.setBlocked(userId, blocked);
        if (blocked) {
            bidRepository.findOpenArticleIdsByUser(userId).forEach(articleId -> removeBids(articleId, userId));
            notifier.blocked(user);
        }
    }

    private void removeBids(Long articleId, Long userId) {
        Article article = articleRepository.getArticleForUpdate(articleId).orElse(null);
        if (article == null || article.isClosed()) {
            return;
        }
        bidRepository.deleteByArticleAndUser(articleId, userId);
        if (userId.equals(article.getWinnerId())) {
            Optional<Bid> highest = bidRepository.findHighest(articleId);
            articleRepository.updatePriceAndWinner(articleId,
                    highest.map(Bid::getAmount).orElse(null), highest.map(Bid::getUsuarioId).orElse(null));
        }
        events.publishEvent(new ArticleChanged(articleId));
    }
}
