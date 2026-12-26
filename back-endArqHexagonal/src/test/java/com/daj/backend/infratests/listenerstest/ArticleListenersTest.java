package com.daj.backend.infratests.listenerstest;

import com.daj.backend.application.events.ArticleChanged;
import com.daj.backend.application.events.PhotoDiscarded;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import com.daj.backend.infra.config.AdminSetup;
import com.daj.backend.infra.converters.ArticleMapper;
import com.daj.backend.infra.dto.articledto.response.ArticleResponse;
import com.daj.backend.infra.listeners.LiveArticleListener;
import com.daj.backend.infra.listeners.PhotoCleanupListener;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class ArticleListenersTest {

    @Test
    void theNewPriceIsSentToWhoeverIsWatching() {
        ArticleRepository articles = mock(ArticleRepository.class);
        ArticleMapper mapper = mock(ArticleMapper.class);
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
        Article article = Article.builder().id(7L).build();
        ArticleResponse response = new ArticleResponse();
        when(articles.getArticle(7L)).thenReturn(Optional.of(article));
        when(mapper.toResponse(article)).thenReturn(response);
        LiveArticleListener listener = new LiveArticleListener(articles, mapper, template);

        listener.sendToViewers(new ArticleChanged(7L));
        listener.sendToViewers(new ArticleChanged(8L)); // ya no existe

        verify(template).convertAndSend("/topic/article/7/price", response);
        verifyNoMoreInteractions(template);
    }

    @Test
    void aPhotoThatCannotBeDeletedDoesNotBreakAnything() {
        ImageRepository images = mock(ImageRepository.class);
        doThrow(new IllegalStateException("S3 no responde")).when(images).delete("rota");
        PhotoCleanupListener listener = new PhotoCleanupListener(images);

        assertThatCode(() -> listener.deletePhoto(new PhotoDiscarded("rota"))).doesNotThrowAnyException();
        listener.deletePhoto(new PhotoDiscarded("buena"));
        verify(images).delete("buena");
    }

    @Test
    void onlyTheConfiguredAccountsBecomeAdmins() {
        UserRepository users = mock(UserRepository.class);
        when(users.makeAdmin("jefa@test.com")).thenReturn(true);
        AdminSetup setup = new AdminSetup(users);
        ReflectionTestUtils.setField(setup, "emails", List.of(" jefa@test.com", "sin.cuenta@test.com"));

        setup.giveAdminRole();

        verify(users).makeAdmin("jefa@test.com");
        verify(users).makeAdmin("sin.cuenta@test.com");
        verifyNoMoreInteractions(users);
    }
}
