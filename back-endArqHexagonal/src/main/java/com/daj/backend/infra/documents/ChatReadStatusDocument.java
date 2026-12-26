package com.daj.backend.infra.documents;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * MongoDB document that tracks the last time a user read a specific article chat.
 * Stored in the "chat_read_status" collection.
 *
 * The composite ID format "userId_articleId" ensures uniqueness per (user, article) pair
 * and makes upsert operations straightforward without extra indexes.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Document(collection = "chat_read_status")
@CompoundIndex(name = "user_article_idx", def = "{'userId': 1, 'articleId': 1}", unique = true)
public class ChatReadStatusDocument {

    @Id
    private String id;  // composite key: "userId_articleId"

    private Long userId;
    private Long articleId;
    private LocalDateTime lastReadAt;
}
