package com.daj.backend.application.usescases.chatmessageusescases;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.exceptions.BusinessRuleException; // <--- Crea esta excepción si no la tienes
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageCreate;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class ChatMessageCreateUseCase implements ChatMessageCreate {

    private final ChatMessageRepository chatMessageRepository;
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final BidRepository bidRepository;

    @Override
    public ChatMessage apply(Long articleIdFromPath, ChatMessage chatMessage) {

        Article article = articleRepository.getArticle(articleIdFromPath)
                .orElseThrow(ArticleNotFoundException::new);

        chatMessage.setArticleId(articleIdFromPath);

        if (article.isClosed()) {
            throw new BusinessRuleException("La subasta ha finalizado, el chat está cerrado.");
        }

        if (userRepository.getUser(chatMessage.getUserId()).isEmpty()) {
            throw new UserNotFoundException(chatMessage.getUserId());
        }

        boolean isSeller = article.getSellerId().equals(chatMessage.getUserId());

        boolean hasBidded = bidRepository.existsByArticleIdAndUserId(
                chatMessage.getArticleId(),
                chatMessage.getUserId()
        );

        if (!hasBidded && !isSeller) {
            throw new BusinessRuleException("Solo el vendedor y quienes han pujado pueden escribir en el chat.");
        }

        return chatMessageRepository.save(chatMessage);
    }
}