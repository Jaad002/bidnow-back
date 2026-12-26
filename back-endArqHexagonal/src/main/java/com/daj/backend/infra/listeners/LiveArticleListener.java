package com.daj.backend.infra.listeners;

import com.daj.backend.application.events.ArticleChanged;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.infra.converters.ArticleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** Manda la subasta, con su precio nuevo, a todos los que la estan mirando. */
@Component
@RequiredArgsConstructor
public class LiveArticleListener {

    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Async("applicationTaskExecutor")
    @TransactionalEventListener(fallbackExecution = true)
    public void sendToViewers(ArticleChanged change) {
        articleRepository.getArticle(change.articleId()).ifPresent(article ->
                messagingTemplate.convertAndSend("/topic/article/" + article.getId() + "/price",
                        articleMapper.toResponse(article)));
    }
}
