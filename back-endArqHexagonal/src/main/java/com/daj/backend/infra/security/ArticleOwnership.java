package com.daj.backend.infra.security;

import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** La usan los @PreAuthorize de ArticleController. */
@Component
@RequiredArgsConstructor
public class ArticleOwnership {

    private final ArticleRepository articleRepository;

    public boolean isSeller(Long articleId, SecurityUser user) {
        return articleRepository.getArticle(articleId)
                .map(article -> article.getSellerId().equals(user.getUser().getId()))
                .orElse(true); // si no existe, que el caso de uso responda 404
    }
}
