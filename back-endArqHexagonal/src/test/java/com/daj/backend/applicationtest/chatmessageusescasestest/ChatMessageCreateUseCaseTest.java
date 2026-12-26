package com.daj.backend.applicationtest.chatmessageusescasestest;

import com.daj.backend.application.usescases.chatmessageusescases.ChatMessageCreateUseCase;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.exceptions.BusinessRuleException;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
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
class ChatMessageCreateUseCaseTest {

    @Mock private ChatMessageRepository chatMessageRepository;
    @Mock private ArticleRepository articleRepository;
    @Mock private UserRepository userRepository;
    @Mock private BidRepository bidRepository;

    @InjectMocks
    private ChatMessageCreateUseCase useCase;

    @Test
    @DisplayName("Debe guardar el mensaje si el artículo está activo y el usuario ha pujado")
    void shouldSaveMessage_WhenUserHasBiddedAndArticleIsActive() {
        Long articleId = 10L;
        Long userId = 50L;
        Long sellerId = 99L;

        Article article = Article.builder()
                .id(articleId)
                .sellerId(sellerId)
                .articleState(ArticleState.ACTIVE)
                .build();

        User user = User.builder().id(userId).build();

        ChatMessage inputMessage = ChatMessage.builder()
                .articleId(articleId)
                .userId(userId)
                .content("Hola, ¿envías a Canarias?")
                .build();

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(article));
        when(userRepository.getUser(userId)).thenReturn(Optional.of(user));
        when(bidRepository.existsByArticleIdAndUserId(articleId, userId)).thenReturn(true);
        when(chatMessageRepository.save(inputMessage)).thenReturn(inputMessage);
        ChatMessage result = useCase.apply(articleId, inputMessage);

        assertNotNull(result);
        assertEquals(articleId, inputMessage.getArticleId());
        verify(chatMessageRepository).save(inputMessage);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el artículo no existe")
    void shouldThrowException_WhenArticleNotFound() {
        Long articleId = 99L;
        ChatMessage message = ChatMessage.builder().articleId(articleId).build();

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.empty());
        assertThrows(ArticleNotFoundException.class, () -> useCase.apply(articleId, message));
    }

    @Test
    @DisplayName("Debe lanzar excepción si la subasta ha finalizado")
    void shouldThrowException_WhenArticleIsFinalized() {
        Long articleId = 10L;
        ChatMessage message = ChatMessage.builder().articleId(articleId).build();

        Article finishedArticle = Article.builder()
                .id(articleId)
                .articleState(ArticleState.FINALIZED)
                .build();

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(finishedArticle));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () ->
                useCase.apply(articleId, message)
        );
        assertEquals("La subasta ha finalizado, el chat está cerrado.", ex.getMessage());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el usuario no existe")
    void shouldThrowException_WhenUserNotFound() {
        Long articleId = 10L;
        Long userId = 50L;
        ChatMessage message = ChatMessage.builder().articleId(articleId).userId(userId).build();
        Article article = Article.builder().id(articleId).articleState(ArticleState.ACTIVE).build();

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(article));
        when(userRepository.getUser(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> useCase.apply(articleId, message));
    }

    @Test
    @DisplayName("Debe lanzar excepción si el usuario no ha pujado")
    void shouldThrowException_WhenUserHasNotBidded() {
        Long articleId = 10L;
        Long userId = 50L;
        Long sellerId = 99L;

        Article article = Article.builder()
                .id(articleId)
                .sellerId(sellerId)
                .articleState(ArticleState.ACTIVE)
                .build();

        User user = User.builder().id(userId).build();
        ChatMessage message = ChatMessage.builder().articleId(articleId).userId(userId).build();

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(article));
        when(userRepository.getUser(userId)).thenReturn(Optional.of(user));

        when(bidRepository.existsByArticleIdAndUserId(articleId, userId)).thenReturn(false);

        BusinessRuleException ex = assertThrows(BusinessRuleException.class, () ->
                useCase.apply(articleId, message)
        );
        assertEquals("Solo el vendedor y quienes han pujado pueden escribir en el chat.", ex.getMessage());
    }


    @Test
    @DisplayName("El vendedor puede responder aunque no haya pujado")
    void sellerCanAnswerWithoutBidding() {

        Long articleId = 10L;
        Long sellerId = 50L;

        Article article = Article.builder()
                .id(articleId)
                .sellerId(sellerId)
                .articleState(ArticleState.ACTIVE)
                .build();

        User user = User.builder().id(sellerId).build();
        ChatMessage message = ChatMessage.builder().articleId(articleId).userId(sellerId).build();

        when(articleRepository.getArticle(articleId)).thenReturn(Optional.of(article));
        when(userRepository.getUser(sellerId)).thenReturn(Optional.of(user));
        when(chatMessageRepository.save(message)).thenReturn(message);
        assertEquals(message, useCase.apply(articleId, message));
    }
}