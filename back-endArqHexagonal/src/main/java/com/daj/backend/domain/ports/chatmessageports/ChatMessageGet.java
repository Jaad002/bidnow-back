package com.daj.backend.domain.ports.chatmessageports;

import com.daj.backend.domain.models.ChatMessage;

import java.util.List;
import java.util.function.Function;

public interface ChatMessageGet extends Function<Long, List<ChatMessage>> {
}
