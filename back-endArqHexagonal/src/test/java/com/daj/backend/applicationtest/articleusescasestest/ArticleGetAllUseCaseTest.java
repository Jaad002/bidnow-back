package com.daj.backend.applicationtest.articleusescasestest;

import com.daj.backend.application.usescases.articleusescases.ArticleGetAllUseCase;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleGetAllUseCaseTest {

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private ArticleGetAllUseCase articleGetAllUseCase;

    @Test
    @DisplayName("Debe devolver la página que da el repositorio")
    void shouldReturnThePage() {
        PageResult<Article> page = new PageResult<>(List.of(Article.builder().id(1L).title("Artículo A").build()), 30);
        when(articleRepository.getPage(ArticleState.ACTIVE, 1, 24)).thenReturn(page);

        assertEquals(page, articleGetAllUseCase.apply(ArticleState.ACTIVE, 1, 24));
    }

    @Test
    @DisplayName("Nadie puede pedir una página enorme ni negativa")
    void shouldLimitThePageSize() {
        articleGetAllUseCase.apply(null, -3, 1_000_000);
        verify(articleRepository).getPage(null, 0, 100);
        articleGetAllUseCase.apply(null, 0, 0);
        verify(articleRepository).getPage(null, 0, 1);
    }
}
