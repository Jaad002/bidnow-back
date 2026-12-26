package com.daj.backend.domain.ports.chatmessageports;

import com.daj.backend.domain.models.ChatMessage;

import java.util.function.BiFunction;

public interface ChatMessageCreate extends BiFunction<Long,ChatMessage,ChatMessage> {
}
