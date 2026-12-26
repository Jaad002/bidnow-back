package com.daj.backend.application.usescases.bidusescases;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.in.BidGetAllByArticle;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class BidGetByArticleUseCase implements BidGetAllByArticle {
    private final BidRepository bidRepository;
    private final ArticleRepository articleRepository;
    @Override
    public List<Bid> apply(Long aLong) {
        articleRepository.getArticle(aLong)
                .orElseThrow(ArticleNotFoundException::new);
        return bidRepository.findByArticle(aLong);
    }
}
