package com.daj.backend.applicationtest.articleusescasestest;

import com.daj.backend.application.usescases.articleusescases.ArticleGetByCategoryUseCase;
import com.daj.backend.application.usescases.articleusescases.ArticleSearchUseCase;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArticleSearchUseCaseTest {

    @Mock private ArticleRepository articleRepository;

    private final List<Article> found = List.of(Article.builder().id(1L).build());

    @Test
    void searchTrimsTheText() {
        when(articleRepository.search("ps5")).thenReturn(found);
        assertThat(new ArticleSearchUseCase(articleRepository).apply("  ps5 ")).isEqualTo(found);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void emptySearchReturnsNothingAndDoesNotTouchTheDatabase(String text) {
        assertThat(new ArticleSearchUseCase(articleRepository).apply(text)).isEmpty();
        verifyNoInteractions(articleRepository);
    }

    @Test
    void returnsTheArticlesOfTheCategory() {
        when(articleRepository.findByCategory(ArticleCategory.MODA)).thenReturn(found);
        assertThat(new ArticleGetByCategoryUseCase(articleRepository).apply(ArticleCategory.MODA)).isEqualTo(found);
    }
}
