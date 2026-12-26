package com.daj.backend.infra.controllers;

import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import java.util.Map;
import com.daj.backend.domain.exceptions.BusinessRuleException;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageCreate;
import org.springframework.stereotype.Controller;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.models.User;
import com.daj.backend.infra.security.SecurityUser;
import org.springframework.security.core.Authentication;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private static final int MAX_LENGTH = 1000;

    private final ChatMessageCreate chatMessageCreate;

    @MessageMapping("/chat/{articleId}/sendMessage")
    @SendTo("/topic/article/{articleId}")
    public ChatMessage sendMessage(@DestinationVariable Long articleId, @Payload ChatMessage received,
                                   Authentication authentication) {
        User author = ((SecurityUser) authentication.getPrincipal()).getUser();
        // Del mensaje recibido solo vale el texto: el autor sale de la sesion y el id y la fecha los pone Mongo.
        return chatMessageCreate.apply(articleId, ChatMessage.builder()
                .articleId(articleId)
                .userId(author.getId())
                .username(author.getUsername())
                .content(validContent(received.getContent()))
                .build());
    }

    /** Si no se puede enviar, se le dice solo a quien lo ha escrito. */
    @MessageExceptionHandler({BusinessRuleException.class, ArticleNotFoundException.class})
    @SendToUser(destinations = "/queue/errors", broadcast = false)
    public Map<String, String> notSent(RuntimeException error) {
        return Map.of("message", error.getMessage());
    }

    private static String validContent(String content) {
        if (content == null || content.isBlank() || content.length() > MAX_LENGTH) {
            throw new BusinessRuleException("El mensaje no puede estar vacío ni tener más de " + MAX_LENGTH + " caracteres.");
        }
        return content.strip();
    }
}
