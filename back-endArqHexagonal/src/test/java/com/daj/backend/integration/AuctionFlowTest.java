package com.daj.backend.integration;

import com.daj.backend.application.events.PhotoDiscarded;
import com.daj.backend.application.events.ArticleChanged;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.event.ApplicationEvents;
import com.daj.backend.domain.ports.articleports.in.ArticleCloseExpired;
import com.daj.backend.domain.models.Notification;
import com.daj.backend.domain.models.ChatMessage;
import com.daj.backend.domain.ports.chatmessageports.ChatMessageRepository;
import com.daj.backend.domain.ports.chatmessageports.out.ChatReadStatusRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** La aplicacion entera, con su seguridad y su base de datos. Solo Mongo esta simulado. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@RecordApplicationEvents
class AuctionFlowTest {

    private static final String PASSWORD = "Prueba1234";
    private static final String NEXT_MONTH = LocalDateTime.now().plusDays(30).withNano(0).toString();
    private static final String EDITED = edited("10", NEXT_MONTH);

    @TempDir static Path uploads;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("app.storage.upload-dir", () -> uploads.toString());
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManager entityManager;
    @Autowired private ApplicationEvents events;
    @Autowired private ArticleCloseExpired closeExpired;
    @MockitoBean private ChatMessageRepository chatMessages;
    @MockitoBean private ChatReadStatusRepository chatReadStatus;

    private long sellerId;
    private long bidderId;
    private String sellerToken;
    private String bidderToken;
    private long articleId;

    @BeforeEach
    void anArticleForSale() throws Exception {
        sellerId = register("flujo.vendedor");
        bidderId = register("flujo.comprador");
        sellerToken = login("flujo.vendedor");
        bidderToken = login("flujo.comprador");
        articleId = id(mockMvc.perform(articleForm("Quijote ilustrado", "libros")
                .header("Authorization", sellerToken)).andExpect(status().isOk()));
        forgetCachedData();
    }

    @Test
    void articleIsFoundBySearchCategoryAndSellerWithoutLoggingIn() throws Exception {
        for (String url : List.of("/v1/articles/search?q=QUIJOTE", "/v1/articles/category/libros",
                "/v1/articles/category/LIBROS", "/v1/articles/seller/" + sellerId, "/v1/articles")) {
            mockMvc.perform(get(url)).andExpect(status().isOk())
                    .andExpect(jsonPath("$[*].id", hasItem((int) articleId)));
        }
        mockMvc.perform(get("/v1/articles/category/moda")).andExpect(jsonPath("$").isEmpty());
        mockMvc.perform(get("/v1/articles/category/inventada")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/v1/articles/search")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void aValidBidRaisesThePriceAndSetsTheWinner() throws Exception {
        long bidId = id(bid(bidderToken, "25").andExpect(status().isOk()));

        for (String url : List.of("/v1/bid/user/" + bidderId, "/v1/bid/article/" + articleId)) {
            authorized(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$[*].id", hasItem((int) bidId)));
        }
        authorized(get("/v1/bid/" + bidId)).andExpect(jsonPath("$.amount").value(25));
        authorized(get("/v1/users/articles/" + articleId))
                .andExpect(jsonPath("$[0].username").value("flujo.comprador"));
    }

    @Test
    void nobodySeesTheBidsOfOthersNorTheListOfUsers() throws Exception {
        long bidId = id(bid(bidderToken, "25").andExpect(status().isOk()));

        for (String url : List.of("/v1/bid", "/v1/bid/user/" + bidderId, "/v1/bid/" + bidId, "/v1/users", "/v1/admin/users")) {
            mockMvc.perform(get(url).header("Authorization", sellerToken)).andExpect(status().isForbidden());
        }
        String admin = adminToken();
        for (String url : List.of("/v1/bid", "/v1/bid/user/" + bidderId, "/v1/users", "/v1/admin/users?q=flujo")) {
            mockMvc.perform(get(url).header("Authorization", admin)).andExpect(status().isOk());
        }
    }

    @Test
    void anAdminFindsUsersWithTheirEmail() throws Exception {
        mockMvc.perform(get("/v1/admin/users?q=COMPRADOR&size=1").header("Authorization", adminToken()))
                .andExpect(header().string("X-Total-Count", "1"))
                .andExpect(jsonPath("$[0].email").value("flujo.comprador@test.com"))
                .andExpect(jsonPath("$[0].role").value("USER"))
                .andExpect(jsonPath("$[0].blocked").value(false))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void blockingABidderReturnsThePriceToTheNextOne() throws Exception {
        register("flujo.rival");
        bid(login("flujo.rival"), "20").andExpect(status().isOk());
        bid(bidderToken, "99999").andExpect(status().isOk());
        String admin = adminToken();

        block(admin, bidderId).andExpect(status().isNoContent());

        mockMvc.perform(get("/v1/articles/" + articleId)).andExpect(jsonPath("$.currentPrice").value(20))
                .andExpect(jsonPath("$.winnerName").value("flujo.rival")).andExpect(jsonPath("$.bidsCount").value(1));
        assertThat(events.stream(ArticleChanged.class)).contains(new ArticleChanged(articleId));
        assertThat(subjectsSent()).contains("Tu cuenta de BidNow está bloqueada");
        authorized(get("/v1/bid/mine")).andExpect(status().isUnauthorized());
        mockMvc.perform(loginRequest("flujo.comprador", PASSWORD)).andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("bloqueada")));

        mockMvc.perform(delete("/v1/admin/users/" + bidderId + "/block").header("Authorization", admin))
                .andExpect(status().isNoContent());
        forgetCachedData();
        mockMvc.perform(loginRequest("flujo.comprador", PASSWORD)).andExpect(status().isOk());
    }

    @Test
    void theArticlesOfABlockedSellerDisappear() throws Exception {
        String admin = adminToken();
        block(admin, sellerId).andExpect(status().isNoContent());

        mockMvc.perform(get("/v1/articles/" + articleId)).andExpect(status().isNotFound());
        mockMvc.perform(get("/v1/articles/search?q=quijote")).andExpect(jsonPath("$").isEmpty());
        bid(bidderToken, "25").andExpect(status().isNotFound());

        long adminId = jdbc.queryForObject("SELECT id FROM users WHERE username = 'flujo.admin'", Long.class);
        block(admin, adminId).andExpect(status().isBadRequest());
        block(admin, 999_999).andExpect(status().isNotFound());
        block(bidderToken, sellerId).andExpect(status().isForbidden());
    }

    @Test
    void anAdminWithdrawsAnArticleEvenWithBids() throws Exception {
        bid(bidderToken, "25").andExpect(status().isOk());
        String admin = adminToken();
        String url = "/v1/admin/articles/" + articleId + "/withdraw";

        mockMvc.perform(json(post(url).header("Authorization", sellerToken), "{\"reason\":\"x\"}")).andExpect(status().isForbidden());
        mockMvc.perform(json(post(url).header("Authorization", admin), "{\"reason\":\" \"}")).andExpect(status().isBadRequest());
        mockMvc.perform(json(post(url).header("Authorization", admin), "{\"reason\":\"Es una copia\"}"))
                .andExpect(status().isNoContent());
        forgetCachedData();

        mockMvc.perform(get("/v1/articles/" + articleId)).andExpect(status().isNotFound());
        assertThat(subjectsSent()).contains("Hemos retirado tu anuncio: Quijote ilustrado", "Subasta cancelada: Quijote ilustrado");
        assertThat(events.stream(Notification.class).map(Notification::getBody)).anyMatch(body -> body.contains("Es una copia"));
        assertThat(events.stream(PhotoDiscarded.class)).hasSize(1);
    }

    private ResultActions block(String token, long userId) throws Exception {
        ResultActions result = mockMvc.perform(put("/v1/admin/users/" + userId + "/block").header("Authorization", token));
        forgetCachedData();
        return result;
    }

    private String adminToken() throws Exception {
        long adminId = register("flujo.admin");
        forgetCachedData();
        jdbc.update("UPDATE users SET role = 'ADMIN' WHERE id = ?", adminId);
        return login("flujo.admin");
    }

    @Test
    void lowBidsAndBidsOnYourOwnArticleAreRejected() throws Exception {
        bid(bidderToken, "10").andExpect(status().isBadRequest());
        bid(sellerToken, "25").andExpect(status().isBadRequest());
    }

    @Test
    void privateEndpointsNeedAValidToken() throws Exception {
        mockMvc.perform(get("/v1/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v1/bid")).andExpect(status().isUnauthorized());
        mockMvc.perform(articleForm("Sin permiso", "libros")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/v1/articles/" + articleId)).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mockMvc.perform(loginRequest("flujo.vendedor", "Incorrecta1")).andExpect(status().isUnauthorized());
        mockMvc.perform(loginRequest("nadie", PASSWORD)).andExpect(status().isUnauthorized());
    }

    @Test
    void afterTenWrongPasswordsTheLoginIsPaused() throws Exception {
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(loginRequest("prueba.claves", "Incorrecta" + i)).andExpect(status().isUnauthorized());
        }
        mockMvc.perform(loginRequest("prueba.claves", "Incorrecta1")).andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("15 minutos")));
        // Las demás cuentas siguen entrando.
        mockMvc.perform(loginRequest("flujo.vendedor", PASSWORD)).andExpect(status().isOk());
    }

    @Test
    void registrationValidatesItsData() throws Exception {
        mockMvc.perform(registration("ab", "corta")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists());
        mockMvc.perform(registration("flujo.vendedor", PASSWORD)).andExpect(status().isConflict());
        mockMvc.perform(registration("Begoña.Núñez", PASSWORD)).andExpect(status().isCreated());
        mockMvc.perform(registration("con espacios", PASSWORD)).andExpect(status().isBadRequest());
    }

    @Test
    void profileCanBeUpdatedWithAPhoto() throws Exception {
        authorized(multipart(HttpMethod.PATCH, "/v1/users/" + bidderId)
                .file(image()).param("username", "flujo.nuevo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("flujo.nuevo"))
                .andExpect(jsonPath("$.profilePhotoUrl").isNotEmpty());
        authorized(get("/v1/users/" + bidderId)).andExpect(jsonPath("$.username").value("flujo.nuevo"));
    }

    @Test
    void patchKeepsTheFieldsThatAreNotSent() throws Exception {
        mockMvc.perform(patch("/v1/articles/" + articleId).header("Authorization", sellerToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Quijote usado\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/v1/articles/" + articleId))
                .andExpect(jsonPath("$.title").value("Quijote usado"))
                .andExpect(jsonPath("$.description").value("novela"))
                .andExpect(jsonPath("$.category").value("LIBROS"));
    }

    @Test
    void articleCanBeDeleted() throws Exception {
        mockMvc.perform(delete("/v1/articles/" + articleId).header("Authorization", sellerToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/v1/articles/" + articleId)).andExpect(status().isNotFound());
    }

    @Test
    void nobodyCanChangeWhatBelongsToSomeoneElse() throws Exception {
        authorized(delete("/v1/articles/" + articleId)).andExpect(status().isForbidden());
        authorized(json(put("/v1/articles/" + articleId), EDITED)).andExpect(status().isForbidden());
        authorized(json(patch("/v1/articles/" + articleId), EDITED)).andExpect(status().isForbidden());
        authorized(multipart(HttpMethod.PATCH, "/v1/users/" + sellerId).param("email", "robado@test.com"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/v1/articles/" + articleId)).andExpect(jsonPath("$.title").value("Quijote ilustrado"));
        mockMvc.perform(get("/v1/users/" + sellerId).header("Authorization", sellerToken))
                .andExpect(jsonPath("$.email").value("flujo.vendedor@test.com"));
        authorized(get("/v1/users/" + sellerId)).andExpect(jsonPath("$.username").value("flujo.vendedor"))
                .andExpect(jsonPath("$.email").isEmpty());
    }

    @Test
    void theSellerIsAlwaysWhoeverIsLoggedIn() throws Exception {
        // El formulario dice que vende sellerId, pero quien envia es el comprador.
        authorized(articleForm("Suplantado", "libros")).andExpect(status().isOk())
                .andExpect(jsonPath("$.sellerId").value(bidderId));
    }

    @Test
    void editingAnArticleKeepsItsPhotoSellerAndBids() throws Exception {
        bid(bidderToken, "25").andExpect(status().isOk());
        mockMvc.perform(json(put("/v1/articles/" + articleId), EDITED).header("Authorization", sellerToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v1/articles/" + articleId))
                .andExpect(jsonPath("$.title").value("Editado"))
                .andExpect(jsonPath("$.category").value("MODA"))
                .andExpect(jsonPath("$.image").isNotEmpty())
                .andExpect(jsonPath("$.sellerId").value(sellerId))
                .andExpect(jsonPath("$.winnerId").value(bidderId))
                .andExpect(jsonPath("$.currentPrice").value(25));
        mockMvc.perform(json(put("/v1/articles/999999"), EDITED).header("Authorization", sellerToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void closedAuctionsRejectBids() throws Exception {
        jdbc.update("UPDATE articles SET closing_date = '2020-01-01' WHERE id = ?", articleId);
        bid(bidderToken, "25").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La subasta ya ha finalizado."));
    }

    @Test
    void aBrokenTokenCountsAsNotLoggedIn() throws Exception {
        mockMvc.perform(get("/v1/bid").header("Authorization", "Bearer basura")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/v1/articles").header("Authorization", "Bearer basura")).andExpect(status().isOk());
    }

    @Test
    void clientMistakesAreNotServerErrors() throws Exception {
        mockMvc.perform(json(post("/v1/auth/login"), "{")).andExpect(status().isBadRequest());
        authorized(multipart("/v1/articles").file(new MockMultipartFile("imageFile", new byte[0]))
                .param("title", "Sin foto").param("startingPrice", "10").param("category", "libros")
                .param("closingDate", NEXT_MONTH)).andExpect(status().isBadRequest());
        // Mismo nombre de usuario con otro email.
        mockMvc.perform(json(post("/v1/users"), "{\"username\":\"flujo.vendedor\",\"email\":\"x@test.com\","
                + "\"password\":\"" + PASSWORD + "\"}")).andExpect(status().isConflict());
    }

    @Test
    void profileCanBeUpdatedWithoutAPhoto() throws Exception {
        authorized(multipart(HttpMethod.PATCH, "/v1/users/" + bidderId).param("username", "sin.foto"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.username").value("sin.foto"));
    }

    @Test
    void chatShowsConversationsAndMarksThemAsRead() throws Exception {
        bid(bidderToken, "25").andExpect(status().isOk());
        ChatMessage message = ChatMessage.builder().articleId(articleId).userId(sellerId).username("vendedor")
                .content("hola").timestamp(LocalDateTime.now()).build();
        when(chatMessages.findLastMessagePerArticle(any())).thenReturn(Map.of(articleId, message));
        when(chatMessages.getHistory(anyLong())).thenReturn(List.of(message));

        authorized(get("/v1/chat/conversations")).andExpect(status().isOk())
                .andExpect(jsonPath("$['" + articleId + "'].lastMessage").value("hola"))
                .andExpect(jsonPath("$['" + articleId + "'].unread").value(true));
        authorized(get("/v1/chat/" + articleId)).andExpect(jsonPath("$[0].content").value("hola"));
        verify(chatReadStatus).markAsRead(eq(bidderId), eq(articleId));
        authorized(post("/v1/chat/" + articleId + "/read")).andExpect(status().isNoContent());
    }

    @Test
    void whenTimeIsUpTheAuctionClosesAndBothSidesGetTheContact() throws Exception {
        bid(bidderToken, "25").andExpect(status().isOk());
        authorized(get("/v1/articles/" + articleId + "/contact")).andExpect(status().isBadRequest());
        jdbc.update("UPDATE articles SET closing_date = '2020-01-01' WHERE id = ?", articleId);

        closeExpired.apply();

        mockMvc.perform(get("/v1/articles/" + articleId))
                .andExpect(jsonPath("$.articleState").value("FINALIZED"))
                .andExpect(jsonPath("$.winnerName").value("flujo.comprador"))
                .andExpect(jsonPath("$.sellerName").value("flujo.vendedor"))
                .andExpect(jsonPath("$.bidsCount").value(1));
        authorized(get("/v1/articles/" + articleId + "/contact"))
                .andExpect(jsonPath("$.email").value("flujo.vendedor@test.com"));
        mockMvc.perform(get("/v1/articles/" + articleId + "/contact").header("Authorization", sellerToken))
                .andExpect(jsonPath("$.email").value("flujo.comprador@test.com"));
        assertThat(subjectsSent()).contains("¡Has ganado: Quijote ilustrado!", "Vendido: Quijote ilustrado");
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM notification WHERE user_id = ?", Integer.class, bidderId))
                .isEqualTo(1);

        closeExpired.apply();
        assertThat(subjectsSent()).as("no se avisa dos veces").hasSize(2);
        mockMvc.perform(get("/v1/articles?state=ACTIVE")).andExpect(jsonPath("$[*].id", not(hasItem((int) articleId))));
    }

    @Test
    void theContactIsPrivate() throws Exception {
        jdbc.update("UPDATE articles SET closing_date = '2020-01-01' WHERE id = ?", articleId);
        mockMvc.perform(get("/v1/articles/" + articleId + "/contact")).andExpect(status().isUnauthorized());
        authorized(get("/v1/articles/" + articleId + "/contact")).andExpect(status().isBadRequest());
        closeExpired.apply();
        assertThat(subjectsSent()).containsExactly("Tu subasta ha terminado sin pujas: Quijote ilustrado");
    }

    @Test
    void myBidsShowEachArticleOnceWithMyHighestBid() throws Exception {
        bid(bidderToken, "25").andExpect(status().isOk());
        bid(bidderToken, "30").andExpect(status().isOk());
        authorized(get("/v1/bid/mine")).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].amount").value(30))
                .andExpect(jsonPath("$[0].article.id").value(articleId))
                .andExpect(jsonPath("$[0].article.winnerId").value(bidderId));
        mockMvc.perform(get("/v1/bid/mine").header("Authorization", sellerToken)).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void theRulesOfTheAuctionCannotChangeOnceThereAreBids() throws Exception {
        bid(bidderToken, "25").andExpect(status().isOk());
        String tomorrow = LocalDateTime.now().plusHours(1).withNano(0).toString();
        for (String change : List.of(edited("12", NEXT_MONTH), edited("10", tomorrow), edited("10", "2020-01-01T00:00:00"))) {
            mockMvc.perform(json(put("/v1/articles/" + articleId), change).header("Authorization", sellerToken))
                    .andExpect(status().isBadRequest());
        }
        mockMvc.perform(delete("/v1/articles/" + articleId).header("Authorization", sellerToken))
                .andExpect(status().isBadRequest());
        jdbc.update("UPDATE articles SET closing_date = '2020-01-01' WHERE id = ?", articleId);
        forgetCachedData();
        mockMvc.perform(json(put("/v1/articles/" + articleId), EDITED).header("Authorization", sellerToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void articlesNeedAPhotoAndAReasonableDate() throws Exception {
        MockMultipartFile page = new MockMultipartFile("imageFile", "foto.html", "image/png", new byte[]{1});
        authorized(multipart("/v1/articles").file(page).param("title", "Trampa").param("startingPrice", "10")
                .param("category", "libros").param("closingDate", NEXT_MONTH)).andExpect(status().isBadRequest());
        for (String date : List.of("2020-01-01T00:00:00", "2099-01-01T00:00:00")) {
            authorized(multipart("/v1/articles").file(image()).param("title", "Fecha").param("startingPrice", "10")
                    .param("category", "libros").param("closingDate", date)).andExpect(status().isBadRequest());
        }
    }

    @Test
    void articlesAreServedInPagesWithTheTotal() throws Exception {
        mockMvc.perform(get("/v1/articles?size=1&page=0")).andExpect(status().isOk())
                .andExpect(header().exists("X-Total-Count")).andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(get("/v1/articles?page=100000")).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void changingThePasswordNeedsTheCurrentOneAndClosesOldSessions() throws Exception {
        String url = "/v1/users/" + bidderId + "/password";
        authorized(json(put(url), passwords("Incorrecta1", "Nueva12345"))).andExpect(status().isBadRequest());
        authorized(json(put(url), passwords(PASSWORD, "corta"))).andExpect(status().isBadRequest());
        mockMvc.perform(json(put(url), passwords(PASSWORD, "Nueva12345")).header("Authorization", sellerToken))
                .andExpect(status().isForbidden());

        String body = authorized(json(put(url), passwords(PASSWORD, "Nueva12345"))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String newToken = "Bearer " + JsonPath.read(body, "$.token");
        forgetCachedData();
        mockMvc.perform(get("/v1/bid/mine").header("Authorization", newToken)).andExpect(status().isOk());
        mockMvc.perform(loginRequest("flujo.comprador", PASSWORD)).andExpect(status().isUnauthorized());
        mockMvc.perform(loginRequest("flujo.comprador", "Nueva12345")).andExpect(status().isOk());

        // Un token anterior al cambio deja de servir.
        jdbc.update("UPDATE users SET password_changed_at = ? WHERE id = ?", LocalDateTime.now().plusSeconds(5), bidderId);
        forgetCachedData();
        authorized(get("/v1/bid/mine")).andExpect(status().isUnauthorized());
    }

    @Test
    void aForgottenPasswordIsReplacedWithTheEmailedLinkOnlyOnce() throws Exception {
        mockMvc.perform(json(post("/v1/auth/forgot-password"), "{\"email\":\"nadie@test.com\"}"))
                .andExpect(status().isNoContent());
        assertThat(subjectsSent()).as("no se avisa ni se revela que no existe").isEmpty();
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(json(post("/v1/auth/forgot-password"), "{\"email\":\"flujo.comprador@test.com\"}"))
                    .andExpect(status().isNoContent());
        }
        Notification email = events.stream(Notification.class).reduce((first, second) -> {
            throw new AssertionError("Dos correos en menos de un minuto");
        }).orElseThrow();
        String token = email.getPath().substring(email.getPath().indexOf('#') + 1);
        assertThat(jdbc.queryForObject("SELECT token_hash FROM password_reset_tokens WHERE user_id = ?",
                String.class, bidderId)).as("se guarda la huella, no el codigo").isNotEqualTo(token).hasSize(64);

        reset("inventado", "Nueva12345").andExpect(status().isBadRequest());
        reset(token, "corta").andExpect(status().isBadRequest());
        reset(token, "Nueva12345").andExpect(status().isNoContent());
        mockMvc.perform(loginRequest("flujo.comprador", "Nueva12345")).andExpect(status().isOk());
        reset(token, "Otra123456").andExpect(status().isBadRequest());
    }

    @Test
    void anOldResetLinkDoesNotWork() throws Exception {
        mockMvc.perform(json(post("/v1/auth/forgot-password"), "{\"email\":\"flujo.comprador@test.com\"}"));
        String path = events.stream(Notification.class).findFirst().orElseThrow().getPath();
        entityManager.flush();
        jdbc.update("UPDATE password_reset_tokens SET expires_at = '2020-01-01' WHERE user_id = ?", bidderId);
        entityManager.clear();
        reset(path.substring(path.indexOf('#') + 1), "Nueva12345").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El enlace no es válido o ha caducado. Pide uno nuevo."));
    }

    @Test
    void aTakenUsernameIsRejectedWithAClearMessage() throws Exception {
        authorized(multipart(HttpMethod.PATCH, "/v1/users/" + bidderId).param("username", "flujo.vendedor"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.message", containsString("flujo.vendedor")));
        authorized(multipart(HttpMethod.PATCH, "/v1/users/" + bidderId).param("username", "con espacio"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.validationErrors.username").exists());
    }

    private ResultActions reset(String token, String password) throws Exception {
        return mockMvc.perform(json(post("/v1/auth/reset-password"),
                "{\"token\":\"%s\",\"newPassword\":\"%s\"}".formatted(token, password)));
    }

    private static String passwords(String current, String next) {
        return "{\"currentPassword\":\"%s\",\"newPassword\":\"%s\"}".formatted(current, next);
    }

    private static String edited(String price, String closingDate) {
        return ("{\"title\":\"Editado\",\"description\":\"otra\",\"startingPrice\":%s,"
                + "\"closingDate\":\"%s\",\"category\":\"MODA\"}").formatted(price, closingDate);
    }

    private List<String> subjectsSent() {
        return events.stream(Notification.class).map(Notification::getSubject).toList();
    }

    private static AbstractMockHttpServletRequestBuilder<?> json(AbstractMockHttpServletRequestBuilder<?> request,
                                                                 String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private ResultActions authorized(AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
        return mockMvc.perform(request.header("Authorization", bidderToken));
    }

    private ResultActions bid(String token, String amount) throws Exception {
        ResultActions result = mockMvc.perform(post("/v1/bid").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":" + amount + ",\"articuloId\":" + articleId + "}"));
        forgetCachedData();
        return result;
    }

    /** El test es una sola transaccion: sin esto se leeria la memoria de Hibernate y no la base de datos. */
    private void forgetCachedData() {
        entityManager.flush();
        entityManager.clear();
    }

    private AbstractMockHttpServletRequestBuilder<?> articleForm(String title, String category) {
        return multipart("/v1/articles").file(image()).param("title", title).param("description", "novela")
                .param("startingPrice", "10").param("closingDate", LocalDateTime.now().plusDays(1).withNano(0).toString())
                .param("category", category).param("sellerId", String.valueOf(sellerId));
    }

    private long register(String username) throws Exception {
        return id(mockMvc.perform(registration(username, PASSWORD)).andExpect(status().isCreated()));
    }

    private static AbstractMockHttpServletRequestBuilder<?> registration(String username, String password) {
        return post("/v1/users").contentType(MediaType.APPLICATION_JSON).content(("{\"username\":\"%s\","
                + "\"email\":\"%s@test.com\",\"password\":\"%s\"}").formatted(username, username, password));
    }

    private String login(String username) throws Exception {
        String body = mockMvc.perform(loginRequest(username, PASSWORD)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.token");
    }

    private static AbstractMockHttpServletRequestBuilder<?> loginRequest(String username, String password) {
        return post("/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s@test.com\",\"password\":\"%s\"}".formatted(username, password));
    }

    private static MockMultipartFile image() {
        return new MockMultipartFile("imageFile", "foto.png", "image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 1, 2, 3});
    }

    private static long id(ResultActions result) throws Exception {
        return ((Number) JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }
}
