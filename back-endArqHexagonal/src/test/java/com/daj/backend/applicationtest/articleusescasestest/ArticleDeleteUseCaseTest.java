package com.daj.backend.applicationtest.articleusescasestest;

import com.daj.backend.application.events.PhotoDiscarded;
import com.daj.backend.application.usescases.articleusescases.ArticleDeleteUseCase;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleDeleteUseCaseTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ApplicationEventPublisher events;

    @InjectMocks
    private ArticleDeleteUseCase articleDeleteUseCase;

    @Test
    @DisplayName("Borra el artículo y avisa de que su foto ya no se usa")
    void shouldDeleteTheArticleAndDiscardItsPhoto() {
        when(articleRepository.getArticleForUpdate(50L))
                .thenReturn(Optional.of(Article.builder().id(50L).image("http://host/images/a.png").build()));

        articleDeleteUseCase.apply(50L);

        verify(articleRepository).delete(50L);
        verify(events).publishEvent(new PhotoDiscarded("http://host/images/a.png"));
    }

    @Test
    @DisplayName("Con pujas no se borra")
    void shouldKeepArticlesWithBids() {
        when(articleRepository.getArticleForUpdate(50L))
                .thenReturn(Optional.of(Article.builder().id(50L).winnerId(7L).build()));

        assertThrows(BusinessRuleValidationException.class, () -> articleDeleteUseCase.apply(50L));
        verify(articleRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Si el artículo no existe, lo dice")
    void shouldThrowException_WhenIdDoesNotExist() {
        when(articleRepository.getArticleForUpdate(99L)).thenReturn(Optional.empty());

        assertThrows(ArticleNotFoundException.class, () -> articleDeleteUseCase.apply(99L));
    }
}
