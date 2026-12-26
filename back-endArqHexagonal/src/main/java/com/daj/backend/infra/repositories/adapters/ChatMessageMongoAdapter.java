package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import com.daj.backend.infra.converters.ChatMesaggeMapper;
import com.daj.backend.infra.documents.ChatDocument;
import com.daj.backend.infra.repositories.mongorepositories.ChatMongoRepository;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * MongoDB adapter implementing ChatMessageRepository.
 *
 * Uses MongoTemplate for the findLastMessagePerArticle aggregation because
 * Spring Data's @Aggregation annotation does not cleanly map $group._id
 * back to a typed field. The aggregation pipeline is:
 *
 *   1. $match   - filter documents to the requested articleIds
 *   2. $sort    - descending by timestamp (so $first gives us the latest)
 *   3. $group   - group by articleId, pick first (= latest) message fields
 */
@Component
@RequiredArgsConstructor
public class ChatMessageMongoAdapter implements ChatMessageRepository {

    private final ChatMongoRepository chatMongoRepository;
    private final ChatMesaggeMapper chatMesaggeMapper;
    private final MongoTemplate mongoTemplate;

    @Override
    public ChatMessage save(ChatMessage message) {
        ChatDocument document = chatMesaggeMapper.toDocument(message);
        chatMongoRepository.save(document);
        return chatMesaggeMapper.toModel(document);
    }

    @Override
    public List<ChatMessage> getHistory(Long articleId) {
        List<ChatDocument> docs = chatMongoRepository.findByArticleIdOrderByTimestampAsc(articleId);
        return docs.stream()
                .map(chatMesaggeMapper::toModel)
                .toList();
    }

    /**
     * Returns the latest ChatMessage for each articleId in a single aggregation query.
     * Articles with no messages are absent from the returned map.
     *
     * Pipeline explanation:
     * - $match  : restrict to the given article IDs (avoids full collection scan)
     * - $sort   : DESC by timestamp so that $first inside $group picks the newest document
     * - $group  : one document per articleId containing the latest message fields
     */
    @Override
    public Map<Long, ChatMessage> findLastMessagePerArticle(List<Long> articleIds) {
        if (articleIds == null || articleIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("articleId").in(articleIds)),
                Aggregation.sort(Sort.by(Sort.Direction.DESC, "timestamp")),
                Aggregation.group("articleId")
                        .first("content").as("content")
                        .first("username").as("username")
                        .first("userId").as("userId")
                        .first("timestamp").as("timestamp")
        );

        AggregationResults<Document> results =
                mongoTemplate.aggregate(aggregation, "chat", Document.class);

        Map<Long, ChatMessage> resultMap = new LinkedHashMap<>();

        for (Document doc : results.getMappedResults()) {
            Long articleId = toLong(doc.get("_id"));
            if (articleId == null) {
                continue;
            }

            ChatMessage message = ChatMessage.builder()
                    .articleId(articleId)
                    .content(doc.getString("content"))
                    .username(doc.getString("username"))
                    .userId(toLong(doc.get("userId")))
                    .timestamp(toLocalDateTime(doc.get("timestamp")))
                    .build();

            resultMap.put(articleId, message);
        }

        return resultMap;
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Long l) return l;
        if (value instanceof Integer i) return i.longValue();
        if (value instanceof Number n) return n.longValue();
        return null;
    }

    private LocalDateTime toLocalDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof LocalDateTime ldt) return ldt;
        if (value instanceof Date d) {
            return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (value instanceof Instant instant) {
            return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        return null;
    }
}
