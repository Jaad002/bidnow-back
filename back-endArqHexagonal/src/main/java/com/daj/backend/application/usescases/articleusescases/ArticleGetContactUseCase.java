package com.daj.backend.application.usescases.articleusescases;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.in.ArticleGetContact;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ArticleGetContactUseCase implements ArticleGetContact {

    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;

    @Override
    public User apply(Long articleId, Long userId) {
        Article article = articleRepository.getArticle(articleId).orElseThrow(ArticleNotFoundException::new);
        boolean isSeller = userId.equals(article.getSellerId());
        boolean isWinner = userId.equals(article.getWinnerId());
        if (article.isSellerBlocked() || !article.isClosed() || !article.hasBids() || !(isSeller || isWinner)) {
            throw new BusinessRuleValidationException(
                    "El contacto solo lo ven el vendedor y el ganador, cuando termina la subasta.");
        }
        Long other = isSeller ? article.getWinnerId() : article.getSellerId();
        return userRepository.getUser(other).orElseThrow(() -> new UserNotFoundException(other));
    }
}
