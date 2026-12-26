package com.daj.backend.infratests.repositoriestest.jparepositoriestest;

import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.infra.entities.ArticleEntity;
import com.daj.backend.infra.entities.UserEntity;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.ArticleJPARepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ArticleJpaRepositoryTest {

    @Autowired
    private ArticleJPARepository articleRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("Debe actualizar el precio actual y el ganador del artículo")
    void shouldUpdatePriceAndWinner() {

        UserEntity seller = new UserEntity();
        seller.setUsername("vendedor");
        seller.setEmail("vendedor@test.com");
        seller.setPassword("pass");
        entityManager.persist(seller);

        UserEntity winner = new UserEntity();
        winner.setUsername("ganador");
        winner.setEmail("ganador@test.com");
        winner.setPassword("pass");
        entityManager.persist(winner);

        ArticleEntity article = new ArticleEntity();
        article.setTitle("PS5");
        article.setDescription("Consola nueva");
        article.setStartingPrice(new BigDecimal("400.00"));
        article.setCurrentPrice(new BigDecimal("400.00"));
        article.setPublicationDate(LocalDateTime.now());
        article.setClosingDate(LocalDateTime.now().plusDays(7));
        article.setArticleState(ArticleState.ACTIVE);
        article.setSeller(seller);
        article.setWinner(null);


        ArticleEntity savedArticle = entityManager.persist(article);
        entityManager.flush();
        BigDecimal newPrice = new BigDecimal("450.00");
        articleRepository.updatePriceAndWinner(savedArticle.getId(), newPrice, winner.getId());
        entityManager.clear();
        ArticleEntity updatedArticle = entityManager.find(ArticleEntity.class, savedArticle.getId());


        assertThat(updatedArticle.getCurrentPrice()).isEqualByComparingTo(newPrice);
        assertThat(updatedArticle.getWinner().getId()).isEqualTo(winner.getId());
    }
}
