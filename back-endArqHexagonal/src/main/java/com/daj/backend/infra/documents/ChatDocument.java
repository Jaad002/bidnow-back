package com.daj.backend.infra.documents;

import lombok.*;
import org.springframework.data.annotation.CreatedDate; // <--- Importante: Paquete org.springframework.data...
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Document(collection = "chat")
public class ChatDocument {

    @Id
    private String id;

    private Long articleId;
    private Long userId;
    private String username;
    private String content;

    @CreatedDate
    private LocalDateTime timestamp;
}