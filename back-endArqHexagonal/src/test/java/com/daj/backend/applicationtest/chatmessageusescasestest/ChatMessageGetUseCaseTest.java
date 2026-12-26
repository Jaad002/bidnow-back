package com.daj.backend.applicationtest.chatmessageusescasestest;

import com.daj.backend.application.usescases.chatmessageusescases.ChatMessageGetUseCase;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatMessageGetUseCaseTest {

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @InjectMocks
    private ChatMessageGetUseCase useCase;

    @Test
    @DisplayName("Debe devolver el historial de mensajes si el artículo existe")
    void shouldReturnChatHistory_WhenArticleExists() {
        Long articleId = 1L;
        Article mockArticle = Article.builder().id(articleId).title("Xbox Series X").build();
        List<ChatMessage> mockHistory = List.of(
                ChatMessage.builder().content("Hola").build(),
                ChatMessage.builder().content("¿Sigue disponible?").build()
        );

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(mockArticle));
        when(chatMessageRepository.getHistory(articleId)).thenReturn(mockHistory);
        List<ChatMessage> result = useCase.apply(articleId);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Hola", result.get(0).getContent());
        verify(articleRepository).getArticle(articleId);
        verify(chatMessageRepository).getHistory(articleId);
    }

    @Test
    @DisplayName("Debe devolver lista vacía si el artículo existe pero no hay mensajes")
    void shouldReturnEmptyList_WhenArticleExistsButNoMessages() {
        Long articleId = 1L;
        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(Article.builder().build()));
        when(chatMessageRepository.getHistory(articleId)).thenReturn(Collections.emptyList());

        List<ChatMessage> result = useCase.apply(articleId);

        assertTrue(result.isEmpty());
        verify(chatMessageRepository).getHistory(articleId);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el artículo no existe y NO buscar mensajes")
    void shouldThrowException_WhenArticleNotFound() {
        Long nonExistentId = 99L;
        when(articleRepository.getArticle(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(ArticleNotFoundException.class, () -> {
            useCase.apply(nonExistentId);
        });
        verify(articleRepository).getArticle(nonExistentId);
        verify(chatMessageRepository, never()).getHistory(any());
    }
}