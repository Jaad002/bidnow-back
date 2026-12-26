package com.daj.backend.infra.repositories.adapters;

import java.time.LocalDateTime;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.springframework.stereotype.Component;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ArticleFileAdapter implements ArticleRepository {

    private final ObjectMapper mapper = new ObjectMapper();
    private final File file = new File("articles.json");
    @SneakyThrows
    private List<Article> readAll() {
        if (!file.exists()) return new ArrayList<>();
        return mapper.readValue(file, new TypeReference<List<Article>>() {
        });
    }
    @SneakyThrows
    private void writeAll(List<Article> articles) {
        mapper.writeValue(file, articles);
    }

    @Override
    public Optional<Article> getArticle(Long id) {
        return readAll().stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<Article> getArticleForUpdate(Long id) {
        return getArticle(id);
    }

    @Override
    public PageResult<Article> getPage(ArticleState state, int page, int size) {
        List<Article> all = readAll().stream().filter(a -> state == null || a.getArticleState() == state).toList();
        return new PageResult<>(all.stream().skip((long) page * size).limit(size).toList(), all.size());
    }

    @Override
    public List<Long> findExpiredIds(LocalDateTime now) {
        return List.of();
    }

    @Override
    public boolean closeIfActive(Long id) {
        return false;
    }

    @Override
    public Article create(Article article) {
        List<Article> articles = readAll();
        Long maxId = articles.stream()
                        .mapToLong(Article::getId)
                        .max()
                        .orElse(0L);
        article.setId(maxId+1);
        articles.add(article);
        writeAll(articles);
        return article;
    }

    @Override
    public Void delete(Long id) {
        List<Article> articles = readAll();
        articles.removeIf(a -> a.getId().equals(id));
        writeAll(articles);
        return null;
    }

    @Override
    public Article update(Article article) {

        return new Article();
    }

    @Override
    public Article patch(Article article) {
        return null;
    }

    @Override
    public List<Article> findBySeller(Long sellerId) {
        return List.of();
    }

    @Override
    public List<Article> findByCategory(ArticleCategory category) {
        return List.of();
    }

    @Override
    public List<Article> search(String text) {
        return List.of();
    }

    @Override
    public void updatePriceAndWinner(Long articleId, BigDecimal newPrice, Long winnerId) {

    }

    @Override
    public List<Article> findAllArticlesByIds(List<Long> list) {
        return List.of();
    }
}


