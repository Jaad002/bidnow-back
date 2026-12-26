package com.daj.backend.application.usescases.chatmessageusescases;

import com.daj.backend.domain.ports.chatmessageports.in.MarkChatAsRead;
import com.daj.backend.domain.ports.chatmessageports.out.ChatReadStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Use case: marks a chat as read for a specific user.
 * Persists the current timestamp as the user's lastReadAt for the given article chat.
 * Called automatically when a user fetches chat history (opening the chat).
 */
@Service
@RequiredArgsConstructor
public class MarkChatAsReadUseCase implements MarkChatAsRead {

    private final ChatReadStatusRepository chatReadStatusRepository;

    @Override
    public void execute(Long userId, Long articleId) {
        chatReadStatusRepository.markAsRead(userId, articleId);
    }
}
