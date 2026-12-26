package com.daj.backend.infra.converters;

import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.infra.documents.ChatDocument;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatMesaggeMapper {
    ChatMessage toModel(ChatDocument chatDocument);
    ChatDocument toDocument(ChatMessage chatMessage);
}
