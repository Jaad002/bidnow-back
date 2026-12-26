package com.daj.backend.domain.ports.adminports.in;

public interface ArticleWithdraw {
    void apply(Long articleId, String reason);
}
