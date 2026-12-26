package com.daj.backend.infratests.controllertest;

import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageGet;
import com.daj.backend.domain.ports.chatmessageports.in.GetUserConversations;
import com.daj.backend.domain.ports.chatmessageports.in.MarkChatAsRead;
import com.daj.backend.infra.controllers.ChatMessageController;
import org.instancio.Instancio;
import static org.instancio.Select.field;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;
import java.util.List;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChatMessageController.class)
class ChatMessageControllerTest extends AbstractControllerTest {


    @MockitoBean
    private ChatMessageGet chatHistoryGet;

    @MockitoBean
    private GetUserConversations getUserConversations;

    @MockitoBean
    private MarkChatAsRead markChatAsRead;

    @Test
    @DisplayName("Debe devolver lista de mensajes y estatus 200 OK cuando existen datos")
    void shouldReturnChatHistory() throws Exception {
        // --- GIVEN ---
        Long articleId = 100L;

        ChatMessage msg1 = Instancio.of(ChatMessage.class)
                .set(field(ChatMessage::getArticleId), articleId)
                .set(field(ChatMessage::getContent), "Hola, ¿sigue disponible?")
                .create();

        ChatMessage msg2 = Instancio.of(ChatMessage.class)
                .set(field(ChatMessage::getArticleId), articleId)
                .set(field(ChatMessage::getUsername), "Vendedor")
                .create();

        List<ChatMessage> mockResponse = List.of(msg1, msg2);

        given(chatHistoryGet.apply(articleId)).willReturn(mockResponse);

        mockMvc.perform(get("/v1/chat/{articleId}", articleId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].content", is("Hola, ¿sigue disponible?")))
                .andExpect(jsonPath("$[1].username", is("Vendedor")));
    }

    @Test
    @DisplayName("Debe devolver lista vacía y 200 OK si no hay mensajes")
    void shouldReturnEmptyListWhenNoHistory() throws Exception {
        Long articleId = 999L;
        given(chatHistoryGet.apply(articleId)).willReturn(Collections.emptyList());

        mockMvc.perform(get("/v1/chat/{articleId}", articleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}