package com.daj.backend.application.usescases.bidusescases;

import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.models.MyBid;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.in.BidGetMine;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BidGetMineUseCase implements BidGetMine {

    private final BidRepository bidRepository;
    private final ArticleRepository articleRepository;

    @Override
    public List<MyBid> apply(Long userId) {
        Map<Long, Bid> highest = bidRepository.findByUser(userId).stream()
                .collect(Collectors.toMap(Bid::getArticuloId, Function.identity(),
                        BinaryOperator.maxBy(Comparator.comparing(Bid::getAmount))));
        if (highest.isEmpty()) {
            return List.of();
        }
        return articleRepository.findAllArticlesByIds(new ArrayList<>(highest.keySet())).stream()
                .map(article -> {
                    Bid bid = highest.get(article.getId());
                    return new MyBid(article, bid.getAmount(), bid.getBid_date());
                })
                .sorted(Comparator.comparing(MyBid::bidDate, Comparator.nullsFirst(Comparator.naturalOrder())).reversed())
                .toList();
    }
}
