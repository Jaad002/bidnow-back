package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.ports.chatmessageports.out.ChatReadStatusRepository;
import com.daj.backend.infra.documents.ChatReadStatusDocument;
import com.daj.backend.infra.repositories.mongorepositories.ChatReadStatusMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * MongoDB adapter for ChatReadStatusRepository port.
 * Performs an upsert: if a record exists for (userId, articleId) it updates lastReadAt;
 * otherwise it creates a new document.
 */
@Component
@RequiredArgsConstructor
public class ChatReadStatusMongoAdapter implements ChatReadStatusRepository {

    private final ChatReadStatusMongoRepository chatReadStatusMongoRepository;

    @Override
    public void markAsRead(Long userId, Long articleId) {
        String compositeId = userId + "_" + articleId;

        ChatReadStatusDocument document = chatReadStatusMongoRepository
                .findByUserIdAndArticleId(userId, articleId)
                .orElse(ChatReadStatusDocument.builder()
                        .id(compositeId)
                        .userId(userId)
                        .articleId(articleId)
                        .build());

        document.setLastReadAt(LocalDateTime.now());
        chatReadStatusMongoRepository.save(document);
    }

    @Override
    public Optional<LocalDateTime> getLastReadAt(Long userId, Long articleId) {
        return chatReadStatusMongoRepository
                .findByUserIdAndArticleId(userId, articleId)
                .map(ChatReadStatusDocument::getLastReadAt);
    }
}
