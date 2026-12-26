package com.daj.backend.domain.ports.chatmessageports.out;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Output port: persists and retrieves per-user read status for each chat.
 * Used to determine whether a conversation has unread messages.
 */
public interface ChatReadStatusRepository {

    /**
     * Records that the given user has read the chat for the given article up to now.
     */
    void markAsRead(Long userId, Long articleId);

    /**
     * Returns the timestamp of the last time the user read this chat,
     * or empty if the user has never opened it.
     */
    Optional<LocalDateTime> getLastReadAt(Long userId, Long articleId);
}
