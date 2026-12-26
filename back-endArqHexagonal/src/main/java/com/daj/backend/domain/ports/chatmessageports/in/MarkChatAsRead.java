package com.daj.backend.domain.ports.chatmessageports.in;

/**
 * Input port: marks all messages in a chat as read for a specific user.
 * Called automatically when a user opens a chat (fetches its history).
 */
public interface MarkChatAsRead {
    void execute(Long userId, Long articleId);
}
