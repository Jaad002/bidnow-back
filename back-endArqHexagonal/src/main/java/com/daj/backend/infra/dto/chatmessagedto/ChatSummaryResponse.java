package com.daj.backend.infra.dto.chatmessagedto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ChatSummaryResponse {
    private Long articleId;
    private String articleTitle;
    private String articleImage;
    private String lastMessage;
    private LocalDateTime lastMessageDate;
}