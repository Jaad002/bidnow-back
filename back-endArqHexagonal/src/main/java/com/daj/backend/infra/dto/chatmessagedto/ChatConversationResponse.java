package com.daj.backend.infra.dto.chatmessagedto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for a single user chat conversation.
 * Returned as the value in the Map&lt;Long, ChatConversationResponse&gt; endpoint response.
 *
 * Fields annotated with @JsonInclude(NON_NULL) so that articles with no messages
 * yet do not pollute the JSON with explicit nulls.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatConversationResponse {

    /** The chat identifier — equals the articleId used as the Map key. */
    private Long chatId;

    private String articleTitle;
    private String articleImage;

    /** Content of the last message. Null if no messages have been sent yet. */
    private String lastMessage;

    /** Username of the person who sent the last message. */
    private String lastMessageSenderName;

    /** userId of the person who sent the last message (useful for "You:" label on frontend). */
    private Long lastMessageSenderId;

    private LocalDateTime lastMessageTimestamp;

    /** True if the authenticated user has unread messages in this conversation. */
    private boolean unread;
}
