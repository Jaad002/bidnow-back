package com.daj.backend.domain.ports.chatmessageports;

import com.daj.backend.domain.models.ChatMessage;

import java.util.List;
import java.util.Map;

public interface ChatMessageRepository {
    ChatMessage save(ChatMessage message);
    List<ChatMessage> getHistory(Long articleId);

    /**
     * Returns the last message for each of the given article IDs using a
     * single aggregation query (avoids N+1 queries).
     * Articles with no messages are absent from the result map.
     */
    Map<Long, ChatMessage> findLastMessagePerArticle(List<Long> articleIds);
}
