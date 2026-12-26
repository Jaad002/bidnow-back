package com.daj.backend.applicationtest.chatmessageusescasestest;

import com.daj.backend.application.usescases.chatmessageusescases.GetUserConversationsUseCase;
import com.daj.backend.application.usescases.chatmessageusescases.MarkChatAsReadUseCase;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.*;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import com.daj.backend.domain.ports.chatmessageports.out.ChatReadStatusRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetUserConversationsUseCaseTest {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 1, 1, 12, 0);

    @Mock private UserRepository userRepository;
    @Mock private BidRepository bidRepository;
    @Mock private ArticleRepository articleRepository;
    @Mock private ChatMessageRepository chatMessageRepository;
    @Mock private ChatReadStatusRepository chatReadStatusRepository;
    @InjectMocks private GetUserConversationsUseCase useCase;

    @Test
    void unknownUserIsRejected() {
        when(userRepository.getUser(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.apply(1L)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void userWithoutBidsHasNoConversations() {
        when(userRepository.getUser(1L)).thenReturn(Optional.of(new User()));
        when(bidRepository.findByUser(1L)).thenReturn(List.of());
        assertThat(useCase.apply(1L)).isEmpty();
    }

    @Test
    void buildsOneConversationPerArticleWithItsUnreadState() {
        when(userRepository.getUser(1L)).thenReturn(Optional.of(new User()));
        // Dos pujas en el 10; el 14 ya no existe.
        when(bidRepository.findByUser(1L)).thenReturn(List.of(bid(10), bid(10), bid(11), bid(12), bid(13), bid(14)));
        List<Long> ids = List.of(10L, 11L, 12L, 13L, 14L);
        when(articleRepository.findAllArticlesByIds(ids))
                .thenReturn(List.of(article(10), article(11), article(12), article(13)));
        when(chatMessageRepository.findLastMessagePerArticle(ids))
                .thenReturn(Map.of(10L, message(10), 11L, message(11), 12L, message(12)));
        when(chatReadStatusRepository.getLastReadAt(1L, 10L)).thenReturn(Optional.of(NOON.minusHours(1)));
        when(chatReadStatusRepository.getLastReadAt(1L, 11L)).thenReturn(Optional.of(NOON.plusHours(1)));
        when(chatReadStatusRepository.getLastReadAt(1L, 12L)).thenReturn(Optional.empty());

        Map<Long, ChatConversation> result = useCase.apply(1L);

        assertThat(result).containsOnlyKeys(10L, 11L, 12L, 13L);
        assertThat(result.get(10L).isUnread()).as("mensaje posterior a la lectura").isTrue();
        assertThat(result.get(11L).isUnread()).as("ya leido").isFalse();
        assertThat(result.get(12L).isUnread()).as("nunca abierto").isTrue();
        assertThat(result.get(13L).isUnread()).as("sin mensajes").isFalse();
        assertThat(result.get(13L).getLastMessage()).isNull();
        assertThat(result.get(10L).getArticleTitle()).isEqualTo("Articulo 10");
        assertThat(result.get(10L).getLastMessage()).isEqualTo("hola");
    }

    @Test
    void theSellerSeesTheChatsOfTheirArticlesOnceSomeoneWrites() {
        when(userRepository.getUser(1L)).thenReturn(Optional.of(new User()));
        when(bidRepository.findByUser(1L)).thenReturn(List.of());
        when(articleRepository.findBySeller(1L)).thenReturn(List.of(article(20), article(21)));
        when(articleRepository.findAllArticlesByIds(anyList())).thenReturn(List.of(article(20), article(21)));
        when(chatMessageRepository.findLastMessagePerArticle(anyList())).thenReturn(Map.of(20L, message(20)));

        Map<Long, ChatConversation> result = useCase.apply(1L);

        assertThat(result).containsOnlyKeys(20L);
        assertThat(result.get(20L).isUnread()).isTrue();
    }

    @Test
    void yourOwnLastMessageIsNotUnread() {
        when(userRepository.getUser(2L)).thenReturn(Optional.of(new User()));
        when(bidRepository.findByUser(2L)).thenReturn(List.of(bid(10)));
        when(articleRepository.findAllArticlesByIds(List.of(10L))).thenReturn(List.of(article(10)));
        when(chatMessageRepository.findLastMessagePerArticle(List.of(10L))).thenReturn(Map.of(10L, message(10)));

        assertThat(useCase.apply(2L).get(10L).isUnread()).isFalse();
    }

    @Test
    void markAsReadDelegatesToTheRepository() {
        new MarkChatAsReadUseCase(chatReadStatusRepository).execute(1L, 10L);
        verify(chatReadStatusRepository).markAsRead(1L, 10L);
    }

    private static Bid bid(long articleId) {
        return Bid.builder().articuloId(articleId).build();
    }

    private static Article article(long id) {
        return Article.builder().id(id).title("Articulo " + id).build();
    }

    private static ChatMessage message(long articleId) {
        return ChatMessage.builder().articleId(articleId).content("hola").username("ana").userId(2L).timestamp(NOON).build();
    }
}
