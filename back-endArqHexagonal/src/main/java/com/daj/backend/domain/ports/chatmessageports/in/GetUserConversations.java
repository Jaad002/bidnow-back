package com.daj.backend.domain.ports.chatmessageports.in;

import com.daj.backend.domain.models.ChatConversation;

import java.util.Map;
import java.util.function.Function;

/**
 * Input port: retrieves all chat conversations for a given user.
 * Returns a Map keyed by chatId (= articleId) for O(1) frontend lookup.
 */
public interface GetUserConversations extends Function<Long, Map<Long, ChatConversation>> {
}
