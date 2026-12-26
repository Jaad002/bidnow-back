package com.daj.backend.integration;

import com.daj.backend.domain.exceptions.BusinessRuleValidationException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.domain.ports.bidports.in.BidCreate;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.notificationports.out.EmailSenderPortOut;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntFunction;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

/** Varias personas pujando en el mismo instante, cada una en su hilo y guardando de verdad. */
@SpringBootTest
class SimultaneousBidsTest {

    private static final int PEOPLE = 8;

    @Autowired private BidCreate bidCreate;
    @Autowired private BidRepository bids;
    @Autowired private ArticleRepository articles;
    @Autowired private UserRepository users;
    @Autowired private JdbcTemplate jdbc;
    @MockitoBean private EmailSenderPortOut email;

    private final List<Long> bidders = new ArrayList<>();
    private Long articleId;

    @BeforeEach
    void anArticleAndItsBidders() {
        Long seller = user("simultaneo.vendedor");
        for (int i = 0; i < PEOPLE; i++) {
            bidders.add(user("simultaneo.comprador" + i));
        }
        articleId = articles.create(Article.builder().title("PS5").startingPrice(BigDecimal.TEN)
                .closingDate(LocalDateTime.now().plusDays(1)).sellerId(seller).build()).getId();
    }

    @AfterEach
    void cleanUp() {
        jdbc.update("DELETE FROM articles WHERE id = ?", articleId);
        jdbc.update("DELETE FROM notification WHERE recipient_email LIKE 'simultaneo.%'");
        jdbc.update("DELETE FROM users WHERE username LIKE 'simultaneo.%'");
    }

    @Test
    void onlyOneOfSeveralEqualBidsIsAccepted() throws Exception {
        assertThat(everyoneBids(i -> new BigDecimal("20"))).isEqualTo(1);
        assertThat(bids.findByArticle(articleId)).hasSize(1);
    }

    @Test
    void theHighestBidAlwaysWins() throws Exception {
        int accepted = everyoneBids(i -> new BigDecimal(20 + i));

        Article article = articles.getArticle(articleId).orElseThrow();
        assertThat(article.getCurrentPrice()).isEqualByComparingTo("27");
        assertThat(article.getWinnerId()).isEqualTo(bidders.get(PEOPLE - 1));
        assertThat(article.getBidsCount()).isEqualTo(accepted);
        List<BigDecimal> amounts = bids.findByArticle(articleId).stream().map(Bid::getAmount).toList();
        assertThat(amounts).as("cada puja supera a la anterior").isSorted().doesNotHaveDuplicates();
    }

    @Test
    void theOutbidPersonIsEmailedOnceTheBidIsSaved() {
        bidCreate.apply(bid(0, new BigDecimal("20")));
        bidCreate.apply(bid(1, new BigDecimal("21")));
        verify(email, timeout(5000)).send(any());
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE user_id = ?", Integer.class,
                bidders.get(0))).as("un aviso, no dos").isEqualTo(1);
    }

    private int everyoneBids(IntFunction<BigDecimal> amount) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(PEOPLE)) {
            for (int i = 0; i < PEOPLE; i++) {
                Bid bid = bid(i, amount.apply(i));
                results.add(pool.submit(() -> {
                    start.await();
                    try {
                        bidCreate.apply(bid);
                        return true;
                    } catch (BusinessRuleValidationException tooLow) {
                        return false;
                    }
                }));
            }
            start.countDown();
        }
        int accepted = 0;
        for (Future<Boolean> result : results) {
            accepted += result.get() ? 1 : 0;
        }
        return accepted;
    }

    private Bid bid(int person, BigDecimal amount) {
        return Bid.builder().articuloId(articleId).usuarioId(bidders.get(person)).amount(amount).build();
    }

    private Long user(String name) {
        return users.create(User.builder().username(name).email(name + "@test.com").password("x").build()).getId();
    }
}
