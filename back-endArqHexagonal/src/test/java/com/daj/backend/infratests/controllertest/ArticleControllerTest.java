package com.daj.backend.infratests.controllertest;

import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import org.instancio.Instancio;
import static org.instancio.Select.field;
import com.daj.backend.domain.ports.articleports.in.*;
import com.daj.backend.infra.controllers.ArticleController;
import com.daj.backend.infra.converters.ArticleMapper;
import com.daj.backend.infra.converters.ImageMapper;
import com.daj.backend.infra.dto.articledto.response.ArticleResponse;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ArticleController.class)
class ArticleControllerTest extends AbstractControllerTest {

    @MockitoBean private ArticleGet articleGet;
    @MockitoBean private ArticleGetAll articleGetAll;
    @MockitoBean private ArticleCreate articleCreate;
    @MockitoBean private ArticleDelete articleDelete;
    @MockitoBean private ArticleUpdate articleUpdate;
    @MockitoBean private ArticlePatch articlePatch;
    @MockitoBean private ArticleMapper articleMapper;
    @MockitoBean private ImageMapper imageMapper;
    @MockitoBean private ArticleGetAllBySeller articleGetAllBySeller;
    @MockitoBean private ArticleGetAllByCategory articleGetAllByCategory;
    @MockitoBean private ArticleSearch articleSearch;
    @MockitoBean private ArticleGetContact articleGetContact;


    @Test
    @DisplayName("GET /v1/articles/{id} - Debería retornar 200 OK y el JSON del artículo")
    void getArticle_ShouldReturn200_WhenExists() throws Exception {
        Long idEsperado = 10L;
        String tituloEsperado = "Monitor 4K";

        Article articleSimulado = Instancio.of(Article.class)
                .set(field(Article::getId), idEsperado)
                .set(field(Article::getTitle), tituloEsperado)
                .create();

        ArticleResponse articleResponse = Instancio.of(ArticleResponse.class)
                .set(field(ArticleResponse::getId), idEsperado)
                .set(field(ArticleResponse::getTitle), tituloEsperado)
                .create();

        when(articleGet.apply(idEsperado)).thenReturn(articleSimulado);
        when(articleMapper.toResponse(articleSimulado)).thenReturn(articleResponse);

        mockMvc.perform(get("/v1/articles/{id}", idEsperado)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idEsperado))
                .andExpect(jsonPath("$.title").value(tituloEsperado));
    }


    @Test
    @DisplayName("GET /v1/articles/{id} - Debería retornar 404 Not Found cuando no existe")
    void getArticle_ShouldReturn404_WhenDoesNotExist() throws Exception {
        Long idNoExistente = 999L;
        when(articleGet.apply(idNoExistente)).thenThrow(new ArticleNotFoundException());
        mockMvc.perform(get("/v1/articles/{id}", idNoExistente)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /v1/articles/seller/{sellerId} - Debería retornar 200 OK con artículos")
    void getArticlesBySeller_ShouldReturn200_WithArticles() throws Exception {
        Long sellerId = 1L;

        List<Article> mockArticles = Instancio.ofList(Article.class)
                .size(1)
                .set(field(Article::getId), 1L)
                .set(field(Article::getTitle), "Monitor 4K")
                .create();

        ArticleResponse articleResponse = Instancio.of(ArticleResponse.class)
                .set(field(ArticleResponse::getId), 1L)
                .set(field(ArticleResponse::getTitle), "Monitor 4K")
                .create();

        when(articleGetAllBySeller.apply(sellerId)).thenReturn(mockArticles);
        when(articleMapper.toResponse(mockArticles.get(0))).thenReturn(articleResponse);

        mockMvc.perform(get("/v1/articles/seller/{sellerId}", sellerId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Monitor 4K"));
    }

    @Test
    void unknownPathIs404AndNotServerError() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/no-existe"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    void nonNumericIdIs400AndNotServerError() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/v1/articles/abc"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isBadRequest());
    }
}
