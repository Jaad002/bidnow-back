package com.daj.backend.domain.models;

import lombok.*;
import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
@NoArgsConstructor
@Builder
public class ChatMessage {
    private String id;
    private Long articleId;
    private Long userId;
    private String username;
    private String content;
    private LocalDateTime timestamp;
}