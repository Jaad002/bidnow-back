package com.daj.backend.domain.ports.articleports.in;

import com.daj.backend.domain.models.User;

public interface ArticleGetContact {
    /** Al terminar la subasta, el vendedor ve al ganador y el ganador al vendedor. */
    User apply(Long articleId, Long userId);
}
