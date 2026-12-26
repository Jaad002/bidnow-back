package com.daj.backend.applicationtest.articleusescasestest;

import com.daj.backend.application.usescases.articleusescases.ArticleGetUseCase;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleGetUseCaseTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticleGetUseCase articleGetUseCase;

    @Test
    @DisplayName("Debe retornar el artículo cuando existe en el repositorio")
    void shouldReturnArticle_WhenIdExists() {

        Long articleId = 1L;
        Article expectedArticle = Article.builder()
                .id(articleId)
                .title("Figura Luffy")
                .build();

        when(articleRepository.getArticle(articleId))
                .thenReturn(Optional.of(expectedArticle));

        Article result = articleGetUseCase.apply(articleId);
        assertNotNull(result);
        assertEquals(articleId, result.getId());
        assertEquals("Figura Luffy", result.getTitle());

        verify(articleRepository, times(1)).getArticle(articleId);
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el artículo NO existe")
    void shouldThrowException_WhenIdDoesNotExist() {
        Long articleId = 999L;
        when(articleRepository.getArticle(articleId))
                .thenReturn(Optional.empty());

        assertThrows(ArticleNotFoundException.class, () -> {
            articleGetUseCase.apply(articleId);
        });

        verify(articleRepository).getArticle(articleId);
    }


}