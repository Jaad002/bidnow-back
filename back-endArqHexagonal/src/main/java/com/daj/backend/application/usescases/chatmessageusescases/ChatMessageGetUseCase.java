package com.daj.backend.application.usescases.chatmessageusescases;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageGet;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class ChatMessageGetUseCase implements ChatMessageGet {
    private final ArticleRepository articleRepository;
    private final ChatMessageRepository chatMessageRepository;
    @Override
    public List<ChatMessage> apply(Long aLong) {
        articleRepository.getArticle(aLong)
                .orElseThrow(ArticleNotFoundException::new);
        return chatMessageRepository.getHistory(aLong);
    }
}
