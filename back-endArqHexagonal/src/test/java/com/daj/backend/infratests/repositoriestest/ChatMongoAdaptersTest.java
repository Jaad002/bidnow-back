package com.daj.backend.infratests.repositoriestest;

import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.infra.converters.ChatMesaggeMapperImpl;
import com.daj.backend.infra.documents.ChatDocument;
import com.daj.backend.infra.documents.ChatReadStatusDocument;
import com.daj.backend.infra.repositories.adapters.ChatMessageMongoAdapter;
import com.daj.backend.infra.repositories.adapters.ChatReadStatusMongoAdapter;
import com.daj.backend.infra.repositories.mongorepositories.ChatMongoRepository;
import com.daj.backend.infra.repositories.mongorepositories.ChatReadStatusMongoRepository;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Mongo simulado: comprueba la traduccion de datos, no la consulta en si. */
@ExtendWith(MockitoExtension.class)
class ChatMongoAdaptersTest {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 1, 1, 12, 0);

    @Mock private ChatMongoRepository chatRepository;
    @Mock private ChatReadStatusMongoRepository readRepository;
    @Mock private MongoTemplate mongoTemplate;
    private ChatMessageMongoAdapter chat;
    private ChatReadStatusMongoAdapter readStatus;

    @BeforeEach
    void setUp() {
        chat = new ChatMessageMongoAdapter(chatRepository, new ChatMesaggeMapperImpl(), mongoTemplate);
        readStatus = new ChatReadStatusMongoAdapter(readRepository);
    }

    @Test
    void savesAndReadsMessages() {
        ChatMessage saved = chat.save(ChatMessage.builder().articleId(10L).content("hola").build());
        assertThat(saved.getContent()).isEqualTo("hola");
        verify(chatRepository).save(any(ChatDocument.class));

        when(chatRepository.findByArticleIdOrderByTimestampAsc(10L))
                .thenReturn(List.of(ChatDocument.builder().articleId(10L).content("hola").build()));
        assertThat(chat.getHistory(10L)).extracting(ChatMessage::getContent).containsExactly("hola");
    }

    @Test
    void lastMessageAcceptsTheNumberAndDateTypesMongoReturns() {
        Date date = Date.from(NOON.atZone(ZoneId.systemDefault()).toInstant());
        givenAggregation(
                new Document("_id", 10L).append("content", "a").append("userId", 1).append("timestamp", date),
                new Document("_id", 11).append("content", "b").append("userId", 2.0).append("timestamp", date.toInstant()),
                new Document("_id", 12L).append("content", "c").append("timestamp", NOON),
                new Document("_id", 13L).append("content", "d").append("userId", "x").append("timestamp", "x"),
                new Document("content", "sin articulo"));

        Map<Long, ChatMessage> result = chat.findLastMessagePerArticle(List.of(10L, 11L, 12L, 13L));

        assertThat(result).containsOnlyKeys(10L, 11L, 12L, 13L);
        assertThat(result.get(10L).getUserId()).isEqualTo(1L);
        assertThat(result.get(11L).getUserId()).isEqualTo(2L);
        assertThat(result.get(13L).getUserId()).isNull();
        assertThat(List.of(result.get(10L), result.get(11L), result.get(12L)))
                .extracting(ChatMessage::getTimestamp).containsOnly(NOON);
        assertThat(result.get(13L).getTimestamp()).isNull();
    }

    @Test
    void withoutArticlesItDoesNotAskMongo() {
        assertThat(chat.findLastMessagePerArticle(null)).isEmpty();
        assertThat(chat.findLastMessagePerArticle(List.of())).isEmpty();
        verifyNoInteractions(mongoTemplate);
    }

    @Test
    void markAsReadCreatesTheRecordTheFirstTime() {
        when(readRepository.findByUserIdAndArticleId(1L, 10L)).thenReturn(Optional.empty());
        readStatus.markAsRead(1L, 10L);

        ArgumentCaptor<ChatReadStatusDocument> saved = ArgumentCaptor.forClass(ChatReadStatusDocument.class);
        verify(readRepository).save(saved.capture());
        assertThat(saved.getValue().getId()).isEqualTo("1_10");
        assertThat(saved.getValue().getLastReadAt()).isNotNull();
    }

    @Test
    void markAsReadUpdatesTheExistingRecord() {
        ChatReadStatusDocument existing = ChatReadStatusDocument.builder().id("1_10").lastReadAt(NOON).build();
        when(readRepository.findByUserIdAndArticleId(1L, 10L)).thenReturn(Optional.of(existing));
        assertThat(readStatus.getLastReadAt(1L, 10L)).contains(NOON);

        readStatus.markAsRead(1L, 10L);

        verify(readRepository).save(existing);
        assertThat(existing.getLastReadAt()).isAfter(NOON);
    }

    private void givenAggregation(Document... documents) {
        when(mongoTemplate.aggregate(any(Aggregation.class), eq("chat"), eq(Document.class)))
                .thenReturn(new AggregationResults<>(List.of(documents), new Document()));
    }
}
