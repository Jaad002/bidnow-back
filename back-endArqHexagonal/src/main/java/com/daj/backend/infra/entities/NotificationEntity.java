package com.daj.backend.infra.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Table(name = "notification")
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String recipientEmail;
    private String subject;
    private String body;

    private Long userId;
    private boolean sent;
    private LocalDateTime createdAt;

}
