package com.daj.backend.applicationtest.articleusescasestest;

import com.daj.backend.application.usescases.articleusescases.ArticlePatchUseCase;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticlePatchUseCaseTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticlePatchUseCase articlePatchUseCase;

    @Test
    @DisplayName("Debe asignar el ID al artículo y llamar al repositorio")
    void shouldSetIdAndCallRepositoryPatch() {
        // GIVEN
        Long articleId = 10L;
        Article inputArticle = Article.builder().title("Título Nuevo").build();
        Article expectedResult = Article.builder().id(articleId).title("Título Nuevo").build();

        when(articleRepository.patch(inputArticle)).thenReturn(expectedResult);
        Article result = articlePatchUseCase.apply(articleId, inputArticle);

        assertNotNull(result);
        assertEquals(articleId, inputArticle.getId());
        verify(articleRepository).patch(inputArticle);
    }

    @Test
    @DisplayName("Debe propagar la excepción si el repositorio falla (ej: no encuentra el ID)")
    void shouldPropagateException_WhenRepositoryFails() {
        Long articleId = 99L;
        Article inputArticle = Article.builder().build();

        doThrow(new ArticleNotFoundException())
                .when(articleRepository).patch(inputArticle);

        assertThrows(ArticleNotFoundException.class, () -> {
            articlePatchUseCase.apply(articleId, inputArticle);
        });

        assertEquals(articleId, inputArticle.getId());
    }

    @Test
    @DisplayName("Debe lanzar NullPointerException si el artículo de entrada es nulo")
    void shouldThrowNPE_WhenArticleIsNull() {
        Long articleId = 1L;
        Article nullArticle = null;


        assertThrows(NullPointerException.class, () -> {
            articlePatchUseCase.apply(articleId, nullArticle);
        });

        verifyNoInteractions(articleRepository);
    }
}