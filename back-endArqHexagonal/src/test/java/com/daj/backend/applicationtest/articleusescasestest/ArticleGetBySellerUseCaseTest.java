package com.daj.backend.applicationtest.articleusescasestest;

import com.daj.backend.application.usescases.articleusescases.ArticleGetBySellerUseCase;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArticleGetBySellerUseCaseTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ArticleGetBySellerUseCase useCase;

    @Test
    @DisplayName("Debe devolver lista de artículos si el vendedor existe")
    void shouldReturnArticles_WhenSellerExists() {

        Long sellerId = 1L;
        User mockUser = User.builder().id(sellerId).username("Vendedor1").build();

        List<Article> mockArticles = List.of(
                Article.builder().id(10L).title("Coche").sellerId(sellerId).build(),
                Article.builder().id(20L).title("Moto").sellerId(sellerId).build()
        );

        when(userRepository.getUser(sellerId)).thenReturn(Optional.of(mockUser));
        when(articleRepository.findBySeller(sellerId)).thenReturn(mockArticles);

        List<Article> result = useCase.apply(sellerId);

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(userRepository).getUser(sellerId);
        verify(articleRepository).findBySeller(sellerId);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el vendedor no existe y NO llamar al repo de artículos")
    void shouldThrowException_WhenSellerDoesNotExist() {
        Long nonExistentSellerId = 99L;

        when(userRepository.getUser(nonExistentSellerId)).thenReturn(Optional.empty());


        assertThrows(UserNotFoundException.class, () -> {
            useCase.apply(nonExistentSellerId);
        });

        verify(userRepository).getUser(nonExistentSellerId);
        verify(articleRepository, never()).findBySeller(any());
    }
}