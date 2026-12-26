package com.daj.backend.applicationtest.bidusescasestest;

import com.daj.backend.application.usescases.bidusescases.BidGetByArticleUseCase;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidGetByArticleUseCaseTest {

    @Mock
    private BidRepository bidRepository;

    @Mock
    private ArticleRepository articleRepository;

    @InjectMocks
    private BidGetByArticleUseCase useCase;

    @Test
    @DisplayName("Debe devolver lista de pujas si el artículo existe")
    void shouldReturnBids_WhenArticleExists() {
        Long articleId = 10L;

        Article mockArticle = Article.builder().id(articleId).title("Nintendo Switch").build();
        List<Bid> mockBids = List.of(
                Bid.builder().id(1L).amount(new BigDecimal("100")).build(),
                Bid.builder().id(2L).amount(new BigDecimal("120")).build()
        );

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(mockArticle));
        when(bidRepository.findByArticle(articleId)).thenReturn(mockBids);

        List<Bid> result = useCase.apply(articleId);

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(articleRepository).getArticle(articleId);
        verify(bidRepository).findByArticle(articleId);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el artículo no existe y NO buscar pujas")
    void shouldThrowException_WhenArticleDoesNotExist() {
        Long nonExistentArticleId = 999L;

        when(articleRepository.getArticle(nonExistentArticleId)).thenReturn(Optional.empty());
        assertThrows(ArticleNotFoundException.class, () -> {
            useCase.apply(nonExistentArticleId);
        });

        verify(articleRepository).getArticle(nonExistentArticleId);
        verify(bidRepository, never()).findByArticle(any());
    }
}