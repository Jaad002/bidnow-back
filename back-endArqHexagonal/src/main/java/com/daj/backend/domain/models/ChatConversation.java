package com.daj.backend.domain.models;

import lombok.*;
import java.time.LocalDateTime;

/**
 * Represents a user's chat conversation summary.
 * Each conversation is scoped to an article (articleId acts as chatId).
 * A user participates in a conversation when they have placed a bid on the article.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ChatConversation {

    /** The chat identifier — equals the articleId used as chat room key. */
    private Long chatId;

    private String articleTitle;
    private String articleImage;

    /** Content of the last message sent in this chat. Null if no messages yet. */
    private String lastMessage;

    /** Display name of the user who sent the last message. */
    private String lastMessageSenderName;

    /** ID of the user who sent the last message. */
    private Long lastMessageSenderId;

    private LocalDateTime lastMessageTimestamp;

    /** True if there are messages newer than the user's last read timestamp. */
    private boolean unread;
}
