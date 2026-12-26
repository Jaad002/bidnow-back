package com.daj.backend.infra.controllers;

import com.daj.backend.domain.models.ChatConversation;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageGet;
import com.daj.backend.domain.ports.chatmessageports.in.GetUserConversations;
import com.daj.backend.domain.ports.chatmessageports.in.MarkChatAsRead;
import com.daj.backend.infra.dto.chatmessagedto.ChatConversationResponse;
import com.daj.backend.infra.security.SecurityUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "API de mensajería en tiempo real y conversaciones")
public class ChatMessageController {

    private final ChatMessageGet chatHistoryGet;
    private final GetUserConversations getUserConversations;
    private final MarkChatAsRead markChatAsRead;


    @Operation(
            summary = "Obtener historial de mensajes de un chat",
            description = "Devuelve todos los mensajes del chat asociado al artículo. " +
                          "Marca automáticamente el chat como leído para el usuario autenticado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial devuelto correctamente"),
            @ApiResponse(responseCode = "404", description = "Artículo no encontrado"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @GetMapping("/{articleId}")
    public ResponseEntity<List<ChatMessage>> getHistory(
            @PathVariable Long articleId,
            @AuthenticationPrincipal SecurityUser securityUser) {

        List<ChatMessage> history = chatHistoryGet.apply(articleId);
        if (securityUser != null) {
            markChatAsRead.execute(securityUser.getUser().getId(), articleId);
        }

        return ResponseEntity.ok(history);
    }

    @Operation(
            summary = "Obtener todas las conversaciones del usuario autenticado",
            description = "Devuelve un mapa de conversaciones de chat indexado por chatId (= articleId). " +
                          "Cada entrada incluye: titulo del articulo, imagen, último mensaje, " +
                          "nombre del remitente, timestamp y estado leído/no leído. " +
                          "Solo aparecen los chats de artículos en los que el usuario ha pujado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conversaciones devueltas correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @GetMapping("/conversations")
    public ResponseEntity<Map<Long, ChatConversationResponse>> getUserConversations(
            @AuthenticationPrincipal SecurityUser securityUser) {

        Long userId = securityUser.getUser().getId();
        Map<Long, ChatConversation> conversations = getUserConversations.apply(userId);

        Map<Long, ChatConversationResponse> response = conversations.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> toResponse(entry.getValue())
                ));

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Marcar chat como leído",
            description = "Registra que el usuario autenticado ha leído todos los mensajes " +
                          "del chat del artículo indicado. Útil para actualizar el indicador " +
                          "de mensajes no leídos sin necesidad de cargar el historial completo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Marcado como leído correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    @PostMapping("/{articleId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long articleId, @AuthenticationPrincipal SecurityUser securityUser) {
        markChatAsRead.execute(securityUser.getUser().getId(), articleId);
        return ResponseEntity.noContent().build();
    }


    private ChatConversationResponse toResponse(ChatConversation conversation) {
        return ChatConversationResponse.builder()
                .chatId(conversation.getChatId())
                .articleTitle(conversation.getArticleTitle())
                .articleImage(conversation.getArticleImage())
                .lastMessage(conversation.getLastMessage())
                .lastMessageSenderName(conversation.getLastMessageSenderName())
                .lastMessageSenderId(conversation.getLastMessageSenderId())
                .lastMessageTimestamp(conversation.getLastMessageTimestamp())
                .unread(conversation.isUnread())
                .build();
    }
}
