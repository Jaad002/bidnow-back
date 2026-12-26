package com.daj.backend.application.usescases.chatmessageusescases;

import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.models.ChatConversation;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import com.daj.backend.domain.ports.chatmessageports.in.GetUserConversations;
import com.daj.backend.domain.ports.chatmessageports.out.ChatReadStatusRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Stream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Use case: builds the full list of chat conversations for an authenticated user.
 *
 * Algorithm:
 * 1. Validate user exists.
 * 2. Their "chat rooms" are the articles they have bid on plus the ones they sell.
 * 3. Bulk-fetch article metadata (title, image) with a single query.
 * 4. Bulk-fetch last message per article via a single MongoDB aggregation.
 * 5. Determine unread status by comparing last message timestamp vs. user's lastReadAt.
 * 6. Assemble and return Map<chatId, ChatConversation>. Own articles nobody has written about are left out.
 */
@Service
@RequiredArgsConstructor
public class GetUserConversationsUseCase implements GetUserConversations {

    private final UserRepository userRepository;
    private final BidRepository bidRepository;
    private final ArticleRepository articleRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatReadStatusRepository chatReadStatusRepository;

    @Override
    public Map<Long, ChatConversation> apply(Long userId) {

        userRepository.getUser(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        Set<Long> selling = articleRepository.findBySeller(userId).stream()
                .map(Article::getId)
                .collect(Collectors.toSet());
        List<Long> articleIds = Stream.concat(
                        bidRepository.findByUser(userId).stream().map(Bid::getArticuloId),
                        selling.stream())
                .distinct()
                .toList();

        if (articleIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, Article> articlesById = articleRepository.findAllArticlesByIds(articleIds).stream()
                .collect(Collectors.toMap(Article::getId, Function.identity()));

        Map<Long, ChatMessage> lastMessages = chatMessageRepository.findLastMessagePerArticle(articleIds);

        Map<Long, ChatConversation> result = new LinkedHashMap<>();

        for (Long articleId : articleIds) {
            Article article = articlesById.get(articleId);
            if (article == null) {
                continue;
            }

            ChatMessage lastMessage = lastMessages.get(articleId);
            if (lastMessage == null && selling.contains(articleId)) {
                continue;
            }
            boolean unread = resolveUnreadStatus(userId, articleId, lastMessage);

            result.put(articleId, ChatConversation.builder()
                    .chatId(articleId)
                    .articleTitle(article.getTitle())
                    .articleImage(article.getImage())
                    .lastMessage(lastMessage != null ? lastMessage.getContent() : null)
                    .lastMessageSenderName(lastMessage != null ? lastMessage.getUsername() : null)
                    .lastMessageSenderId(lastMessage != null ? lastMessage.getUserId() : null)
                    .lastMessageTimestamp(lastMessage != null ? lastMessage.getTimestamp() : null)
                    .unread(unread)
                    .build());
        }

        return result;
    }

    private boolean resolveUnreadStatus(Long userId, Long articleId, ChatMessage lastMessage) {
        // Lo que escribe uno mismo ya lo ha leido
        if (lastMessage == null || userId.equals(lastMessage.getUserId())) {
            return false;
        }
        Optional<LocalDateTime> lastReadAt = chatReadStatusRepository.getLastReadAt(userId, articleId);
        // Unread if the user has never opened the chat, or the last message arrived after last read
        return lastReadAt
                .map(readAt -> lastMessage.getTimestamp().isAfter(readAt))
                .orElse(true);
    }
}
