package com.daj.backend.applicationtest.bidusescasestest;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.application.events.ArticleChanged;
import org.junit.jupiter.api.BeforeEach;
import com.daj.backend.application.notifications.UserNotifier;
import com.daj.backend.application.usescases.bidusescases.BidCreateUseCase;
import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.models.Notification;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.notificationports.out.NotificationRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidCreateUseCaseTest {

    @Mock private BidRepository bidRepository;
    @Mock private ArticleRepository articleRepository;
    @Mock private UserRepository userRepository;
    @Mock private NotificationRepository notificationRepository;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private ApplicationEventPublisher priceEvents;

    private BidCreateUseCase useCase;

    @BeforeEach
    void setUp() {
        lenient().when(notificationRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        useCase = new BidCreateUseCase(bidRepository, articleRepository, userRepository,
                new UserNotifier(notificationRepository, eventPublisher), priceEvents);
    }

    @Test
    @DisplayName("Debe crear puja, actualizar artículo y NOTIFICAR al ganador anterior")
    void shouldCreateBidAndNotifyPreviousWinner() {
        Long articleId = 10L;
        Long sellerId = 50L;
        Long previousWinnerId = 60L;
        Long newBidderId = 70L;

        Article article = Article.builder()
                .id(articleId)
                .sellerId(sellerId)
                .currentPrice(new BigDecimal("100.00"))
                .winnerId(previousWinnerId)
                .title("PS5")
                .build();

        Bid newBid = Bid.builder()
                .articuloId(articleId)
                .usuarioId(newBidderId)
                .amount(new BigDecimal("120.00"))
                .build();

        User loserUser = User.builder().id(previousWinnerId).email("loser@mail.com").build();

        when(articleRepository.getArticleForUpdate(articleId)).thenReturn(Optional.of(article));
        when(userRepository.getUser(previousWinnerId)).thenReturn(Optional.of(loserUser));
        when(bidRepository.create(newBid)).thenReturn(newBid);

        Bid result = useCase.apply(newBid);
        assertNotNull(result);

        verify(articleRepository).updatePriceAndWinner(articleId, new BigDecimal("120.00"), newBidderId);
        verify(notificationRepository).save(any(Notification.class));
        verify(priceEvents).publishEvent(new ArticleChanged(articleId));
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(eventPublisher).publishEvent(captor.capture());

        Notification capturedNotif = captor.getValue();
        assertEquals("loser@mail.com", capturedNotif.getRecipientEmail());
        assertTrue(capturedNotif.getSubject().contains("PS5"));
    }

    @Test
    @DisplayName("Debe crear puja y NO notificar si no había ganador previo")
    void shouldCreateBidWithoutNotification_WhenNoPreviousWinner() {
        Article article = Article.builder()
                .id(1L)
                .sellerId(50L)
                .currentPrice(null)
                .startingPrice(new BigDecimal("50.00"))
                .winnerId(null)
                .build();

        Bid newBid = Bid.builder()
                .articuloId(1L)
                .usuarioId(70L)
                .amount(new BigDecimal("60.00"))
                .build();

        when(articleRepository.getArticleForUpdate(1L)).thenReturn(Optional.of(article));
        when(bidRepository.create(newBid)).thenReturn(newBid);

        useCase.apply(newBid);
        verify(notificationRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
        verify(userRepository, never()).getUser(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el vendedor intenta pujar en su artículo")
    void shouldThrowException_WhenSellerBidsOnOwnArticle() {
        Long userId = 50L;
        Article article = Article.builder().id(1L).sellerId(userId).build();
        Bid bid = Bid.builder().articuloId(1L).usuarioId(userId).build();
        when(articleRepository.getArticleForUpdate(1L)).thenReturn(Optional.of(article));

        assertThrows(BusinessRuleValidationException.class, () -> useCase.apply(bid));

        verify(bidRepository, never()).create(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción si la puja no supera el precio actual")
    void shouldThrowException_WhenBidIsTooLow() {
        Article article = Article.builder()
                .id(1L)
                .sellerId(50L)
                .currentPrice(new BigDecimal("100.00"))
                .build();

        Bid lowBid = Bid.builder()
                .articuloId(1L)
                .usuarioId(70L)
                .amount(new BigDecimal("90.00"))
                .build();

        when(articleRepository.getArticleForUpdate(1L)).thenReturn(Optional.of(article));

        assertThrows(BusinessRuleValidationException.class, () -> useCase.apply(lowBid));
    }

    @Test
    @DisplayName("No se puede pujar por el artículo de un vendedor bloqueado")
    void shouldThrowException_WhenSellerIsBlocked() {
        when(articleRepository.getArticleForUpdate(1L))
                .thenReturn(Optional.of(Article.builder().id(1L).sellerId(50L).sellerBlocked(true).build()));

        Bid bid = Bid.builder().articuloId(1L).usuarioId(70L).amount(BigDecimal.TEN).build();
        assertThrows(ArticleNotFoundException.class, () -> useCase.apply(bid));
        verify(bidRepository, never()).create(any());
    }
}
