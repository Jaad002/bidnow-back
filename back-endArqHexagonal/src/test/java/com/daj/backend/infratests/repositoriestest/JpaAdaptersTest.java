package com.daj.backend.infratests.repositoriestest;

import com.daj.backend.domain.models.Role;
import static org.assertj.core.api.Assertions.within;
import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.*;
import com.daj.backend.infra.converters.*;
import com.daj.backend.infra.repositories.adapters.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Los adaptadores contra una base de datos H2 real, con las tablas que crea Flyway. */
@DataJpaTest
@Import({ArticleJPArepositoryAdapter.class, BidJPArepositoryAdapter.class, UserJPArepositoryAdapter.class,
        NotificationJPArepositoryAdapter.class, ArticleMapperImpl.class, BidMapperImpl.class, UserMapperImpl.class,
        NotificationMapperImpl.class})
class JpaAdaptersTest {

    @Autowired private ArticleJPArepositoryAdapter articles;
    @Autowired private BidJPArepositoryAdapter bids;
    @Autowired private UserJPArepositoryAdapter users;
    @Autowired private NotificationJPArepositoryAdapter notifications;
    @Autowired private TestEntityManager entityManager;

    private User seller;
    private User bidder;

    @BeforeEach
    void createUsers() {
        seller = users.create(user("vendedor"));
        bidder = users.create(user("comprador"));
    }

    @Test
    void searchLooksInTitleAndDescriptionIgnoringCase() {
        article("PlayStation 5", "consola", ArticleCategory.ELECTRONICA, 2);
        article("Mando", "para PLAYSTATION", ArticleCategory.ELECTRONICA, 1);
        article("Camiseta", "talla M", ArticleCategory.MODA, 1);

        assertThat(articles.search("playstation")).extracting(Article::getTitle)
                .as("primero el que cierra antes").containsExactly("Mando", "PlayStation 5");
        assertThat(articles.search("bicicleta")).isEmpty();
    }

    @Test
    void searchTreatsWildcardsAsNormalText() {
        article("Descuento 50%", "oferta", ArticleCategory.GENERAL, 1);
        article("Camiseta", "talla M", ArticleCategory.MODA, 1);

        assertThat(articles.search("%")).extracting(Article::getTitle).containsExactly("Descuento 50%");
        assertThat(articles.search("_")).isEmpty();
    }

    @Test
    void findByCategoryReturnsOnlyThatCategoryWithItsSeller() {
        article("Quijote", "novela", ArticleCategory.LIBROS, 1);
        article("Camiseta", "talla M", ArticleCategory.MODA, 1);

        List<Article> books = articles.findByCategory(ArticleCategory.LIBROS);

        assertThat(books).extracting(Article::getTitle).containsExactly("Quijote");
        assertThat(books.get(0).getSellerId()).isEqualTo(seller.getId());
    }

    @Test
    void articleCanBeCreatedReadAndDeleted() {
        Long id = article("Quijote", "novela", ArticleCategory.LIBROS, 1).getId();

        assertThat(articles.getArticle(id)).get().extracting(Article::getTitle).isEqualTo("Quijote");
        assertThat(articles.getPage(null, 0, 10).items()).extracting(Article::getId).contains(id);
        assertThat(articles.findBySeller(seller.getId())).hasSize(1);
        assertThat(articles.findAllArticlesByIds(List.of(id))).hasSize(1);

        articles.delete(id);
        flush();
        assertThat(articles.getArticle(id)).isEmpty();
    }

    @Test
    void patchChangesOnlyTheFieldsSent() {
        Long id = article("Quijote", "novela", ArticleCategory.LIBROS, 1).getId();
        Article change = articles.getArticle(id).orElseThrow();
        change.setTitle("Don Quijote");
        change.setDescription(null);

        articles.patch(change);
        flush();

        Article saved = articles.getArticle(id).orElseThrow();
        assertThat(saved.getTitle()).isEqualTo("Don Quijote");
        assertThat(saved.getDescription()).isEqualTo("novela");
    }

    @Test
    void missingRowsAreReported() {
        Article missing = Article.builder().id(999L).sellerId(999L).build();
        assertThatThrownBy(() -> articles.delete(999L)).isInstanceOf(ArticleNotFoundException.class);
        assertThatThrownBy(() -> articles.patch(missing)).isInstanceOf(ArticleNotFoundException.class);
        assertThatThrownBy(() -> articles.update(missing)).isInstanceOf(ArticleNotFoundException.class);
        assertThatThrownBy(() -> articles.create(missing)).isInstanceOf(UserNotFoundException.class);
        assertThatThrownBy(() -> users.patch(999L, new User())).isInstanceOf(UserNotFoundException.class);
        assertThatThrownBy(() -> bids.create(bid(1L, 999L, "5"))).isInstanceOf(UserNotFoundException.class);
        assertThatThrownBy(() -> bids.create(bid(999L, bidder.getId(), "5"))).isInstanceOf(ArticleNotFoundException.class);
    }

    @Test
    void bidIsStoredAndFoundByUserAndByArticle() {
        Long articleId = article("Quijote", "novela", ArticleCategory.LIBROS, 1).getId();
        Bid saved = bids.create(bid(articleId, bidder.getId(), "25.50"));
        flush();

        assertThat(bids.getBid(saved.getId())).get().extracting(Bid::getArticuloId).isEqualTo(articleId);
        assertThat(bids.getAll()).hasSize(1);
        assertThat(bids.findByUser(bidder.getId())).hasSize(1);
        assertThat(bids.findByArticle(articleId)).singleElement()
                .satisfies(b -> assertThat(b.getAmount()).isEqualByComparingTo("25.50"));
        assertThat(bids.existsByArticleIdAndUserId(articleId, bidder.getId())).isTrue();
        assertThat(bids.existsByArticleIdAndUserId(articleId, seller.getId())).isFalse();
        assertThat(users.getAllByArticleId(articleId)).extracting(User::getUsername).containsExactly("comprador");
    }

    @Test
    void articlesCarrySellerNameWinnerNameAndNumberOfBids() {
        Long id = article("Quijote", "novela", ArticleCategory.LIBROS, 1).getId();
        assertThat(articles.getArticle(id).orElseThrow().getBidsCount()).isZero();
        bids.create(bid(id, bidder.getId(), "25"));
        bids.create(bid(id, bidder.getId(), "30"));
        articles.updatePriceAndWinner(id, new BigDecimal("30"), bidder.getId());
        flush();

        Article saved = articles.getArticle(id).orElseThrow();
        assertThat(saved.getSellerName()).isEqualTo("vendedor");
        assertThat(saved.getWinnerName()).isEqualTo("comprador");
        assertThat(saved.getBidsCount()).isEqualTo(2);
        assertThat(articles.getArticleForUpdate(id).orElseThrow().getBidsCount()).isEqualTo(2);
    }

    @Test
    void openArticlesComeInPagesAndTheFirstToCloseGoesFirst() {
        article("Tercero", "", ArticleCategory.GENERAL, 3);
        article("Primero", "", ArticleCategory.GENERAL, 1);
        article("Segundo", "", ArticleCategory.GENERAL, 2);
        Long closed = article("Cerrado", "", ArticleCategory.GENERAL, 1).getId();
        articles.closeIfActive(closed);

        PageResult<Article> first = articles.getPage(ArticleState.ACTIVE, 0, 2);
        assertThat(first.total()).isEqualTo(3);
        assertThat(first.items()).extracting(Article::getTitle).containsExactly("Primero", "Segundo");
        assertThat(articles.getPage(ArticleState.ACTIVE, 1, 2).items()).extracting(Article::getTitle)
                .containsExactly("Tercero");
    }

    @Test
    void anExpiredArticleIsClosedOnlyOnce() {
        Long expired = article("Pasado", "", ArticleCategory.GENERAL, -1).getId();
        Long open = article("Abierto", "", ArticleCategory.GENERAL, 1).getId();

        assertThat(articles.findExpiredIds(LocalDateTime.now())).contains(expired).doesNotContain(open);
        assertThat(articles.closeIfActive(expired)).isTrue();
        assertThat(articles.closeIfActive(expired)).as("otra copia de la app llega tarde").isFalse();
        assertThat(articles.getArticle(expired).orElseThrow().getArticleState()).isEqualTo(ArticleState.FINALIZED);
        assertThat(articles.findExpiredIds(LocalDateTime.now())).doesNotContain(expired);
    }

    @Test
    void userPatchKeepsTheRegistrationDate() {
        LocalDateTime before = users.getUser(bidder.getId()).orElseThrow().getRegistrationDate();
        users.patch(bidder.getId(), User.builder().username("nuevo").build());
        flush();
        assertThat(users.getUser(bidder.getId()).orElseThrow().getRegistrationDate())
                .isCloseTo(before, within(1, java.time.temporal.ChronoUnit.MICROS));
    }

    @Test
    void userPatchNeverChangesThePassword() {
        users.patch(bidder.getId(), User.builder().username("nuevo").password("otra").build());
        flush();

        User saved = users.getUser(bidder.getId()).orElseThrow();
        assertThat(saved.getUsername()).isEqualTo("nuevo");
        assertThat(saved.getEmail()).isEqualTo("comprador@test.com");
        assertThat(saved.getPassword()).isEqualTo("hash");
    }

    @Test
    void userLookups() {
        assertThat(users.getAll()).hasSize(2);
        assertThat(users.existsByEmail("vendedor@test.com")).isTrue();
        assertThat(users.existsByUsername("nadie")).isFalse();
        assertThat(users.findByEmail("vendedor@test.com")).isPresent();
    }

    @Test
    void notificationIsStored() {
        Notification saved = notifications.save(Notification.builder().subject("Te han superado").userId(1L).build());
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getSubject()).isEqualTo("Te han superado");
    }

    @Test
    void articlesOfABlockedSellerAreHiddenUntilTheyAreUnblocked() {
        Long id = article("Quijote", "novela", ArticleCategory.LIBROS, 1).getId();

        users.setBlocked(seller.getId(), true);
        flush();
        assertThat(articles.getPage(null, 0, 10).items()).isEmpty();
        assertThat(articles.getPage(ArticleState.ACTIVE, 0, 10).total()).isZero();
        assertThat(articles.search("quijote")).isEmpty();
        assertThat(articles.findByCategory(ArticleCategory.LIBROS)).isEmpty();
        assertThat(articles.findBySeller(seller.getId())).isEmpty();
        assertThat(articles.getArticle(id).orElseThrow().isSellerBlocked()).isTrue();

        users.setBlocked(seller.getId(), false);
        flush();
        assertThat(articles.search("quijote")).hasSize(1);
        assertThat(articles.getPage(ArticleState.ACTIVE, 0, 10).total()).isEqualTo(1);
    }

    @Test
    void theBidsOfOneUserCanBeRemoved() {
        Long id = article("Quijote", "novela", ArticleCategory.LIBROS, 1).getId();
        Long closed = article("Cerrado", "", ArticleCategory.LIBROS, 1).getId();
        User other = users.create(user("otra"));
        bids.create(bid(id, other.getId(), "20"));
        bids.create(bid(id, bidder.getId(), "30"));
        bids.create(bid(id, bidder.getId(), "40"));
        bids.create(bid(closed, bidder.getId(), "40"));
        articles.closeIfActive(closed);
        flush();

        assertThat(bids.findOpenArticleIdsByUser(bidder.getId())).containsExactly(id);
        assertThat(bids.findHighest(id).orElseThrow().getAmount()).isEqualByComparingTo("40");
        bids.deleteByArticleAndUser(id, bidder.getId());
        assertThat(bids.findHighest(id).orElseThrow().getUsuarioId()).isEqualTo(other.getId());
        assertThat(bids.findByUser(bidder.getId())).extracting(Bid::getArticuloId).containsExactly(closed);
    }

    @Test
    void anArticleWithBidsCanBeDeletedWithThem() {
        Long id = article("Quijote", "novela", ArticleCategory.LIBROS, 1).getId();
        bids.create(bid(id, bidder.getId(), "20"));
        articles.updatePriceAndWinner(id, new BigDecimal("20"), bidder.getId());
        flush();

        articles.delete(id);
        flush();
        assertThat(articles.getArticle(id)).isEmpty();
        assertThat(bids.findByArticle(id)).isEmpty();
    }

    @Test
    void usersAreFoundByNameOrEmailAndCanBecomeAdmins() {
        assertThat(users.findPage("VENDE", 0, 10).items()).extracting(User::getUsername).containsExactly("vendedor");
        assertThat(users.findPage("@test.com", 0, 1).total()).isEqualTo(2);
        assertThat(seller.getRole()).isEqualTo(Role.USER);

        assertThat(users.makeAdmin("vendedor@test.com")).isTrue();
        assertThat(users.makeAdmin("nadie@test.com")).isFalse();
        users.patch(seller.getId(), User.builder().username("nuevo").build());
        flush();
        assertThat(users.getUser(seller.getId()).orElseThrow().getRole()).as("editar el perfil no quita el permiso")
                .isEqualTo(Role.ADMIN);
    }

    private Article article(String title, String description, ArticleCategory category, int daysToClose) {
        Article saved = articles.create(Article.builder().title(title).description(description).category(category)
                .startingPrice(BigDecimal.TEN).closingDate(LocalDateTime.now().plusDays(daysToClose))
                .sellerId(seller.getId()).build());
        flush();
        return saved;
    }

    private static User user(String name) {
        return User.builder().username(name).email(name + "@test.com").password("hash").build();
    }

    private static Bid bid(Long articleId, Long userId, String amount) {
        return Bid.builder().articuloId(articleId).usuarioId(userId).amount(new BigDecimal(amount)).build();
    }

    /** Vacia la memoria de Hibernate para leer de verdad de la base de datos. */
    private void flush() {
        entityManager.flush();
        entityManager.clear();
    }
}
