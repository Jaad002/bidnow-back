package com.daj.backend.infratests.converterstest;

import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.infra.converters.ChatMesaggeMapper;
import com.daj.backend.infra.documents.ChatDocument;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ChatMessageMapperTest {


    private final ChatMesaggeMapper mapper = Mappers.getMapper(ChatMesaggeMapper.class);
    @Test
    @DisplayName("Debe convertir correctamente de ChatDocument a ChatMessage (Model)")
    void shouldMapDocumentToModel() {
        LocalDateTime now = LocalDateTime.now();
        ChatDocument document = ChatDocument.builder()
                .id("654a3b2c1d")
                .articleId(101L)
                .userId(500L)
                .username("Juan Perez")
                .content("Hola mundo")
                .timestamp(now)
                .build();

        ChatMessage result = mapper.toModel(document);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(document.getId());
        assertThat(result.getArticleId()).isEqualTo(document.getArticleId());
        assertThat(result.getUserId()).isEqualTo(document.getUserId());
        assertThat(result.getUsername()).isEqualTo(document.getUsername());
        assertThat(result.getContent()).isEqualTo(document.getContent());
        assertThat(result.getTimestamp()).isEqualTo(document.getTimestamp());
    }

    @Test
    @DisplayName("Debe convertir correctamente de ChatMessage a ChatDocument (Entity)")
    void shouldMapModelToDocument() {
        LocalDateTime now = LocalDateTime.now();
        ChatMessage model = ChatMessage.builder()
                .id("12345abcde")
                .articleId(202L)
                .userId(999L)
                .username("Maria Lopez")
                .content("Prueba de mensaje")
                .timestamp(now)
                .build();

        ChatDocument result = mapper.toDocument(model);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(model.getId());
        assertThat(result.getArticleId()).isEqualTo(model.getArticleId());
        assertThat(result.getUserId()).isEqualTo(model.getUserId());
        assertThat(result.getUsername()).isEqualTo(model.getUsername());
        assertThat(result.getContent()).isEqualTo(model.getContent());
        assertThat(result.getTimestamp()).isEqualTo(model.getTimestamp());
    }

    @Test
    @DisplayName("Debe manejar valores nulos devolviendo null")
    void shouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toModel(null)).isNull();
        assertThat(mapper.toDocument(null)).isNull();
    }
}