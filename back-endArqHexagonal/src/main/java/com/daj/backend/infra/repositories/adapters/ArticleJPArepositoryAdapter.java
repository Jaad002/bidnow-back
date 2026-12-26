package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.exceptions.UserNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Page;
import java.time.LocalDateTime;
import com.daj.backend.domain.models.ArticleState;
import com.daj.backend.domain.models.PageResult;
import com.daj.backend.domain.models.ArticleCategory;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Article;
import com.daj.backend.domain.ports.articleports.out.ArticleRepository;
import com.daj.backend.infra.converters.ArticleMapper;
import com.daj.backend.infra.entities.ArticleEntity;
import com.daj.backend.infra.entities.UserEntity;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.ArticleJPARepository;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.UserJPArepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@Primary
public class ArticleJPArepositoryAdapter implements ArticleRepository {

    private final UserJPArepository userJPArepository;
    private final ArticleJPARepository articleJPARepository;
    private final ArticleMapper articleMapper;

    public ArticleJPArepositoryAdapter(UserJPArepository userJPArepository, ArticleJPARepository articleJPARepository, ArticleMapper articleMapper) {
        this.userJPArepository = userJPArepository;
        this.articleJPARepository = articleJPARepository;
        this.articleMapper = articleMapper;
    }

    @Override
    public Optional<Article> getArticle(Long id) {
        return articleJPARepository.findById(id)
                .map(articleMapper::toModel);
    }

    @Override
    public Optional<Article> getArticleForUpdate(Long id) {
        return articleJPARepository.findByIdForUpdate(id)
                .map(articleMapper::toModel);
    }

    @Override
    public PageResult<Article> getPage(ArticleState state, int page, int size) {
        // Las abiertas, primero las que antes acaban; en la lista completa, primero las mas nuevas.
        Page<ArticleEntity> found = state == null
                ? articleJPARepository.findBySellerBlockedFalse(PageRequest.of(page, size, Sort.by("id").descending()))
                : articleJPARepository.findByArticleStateAndSellerBlockedFalse(state, PageRequest.of(page, size, Sort.by("closingDate", "id")));
        return new PageResult<>(found.stream().map(articleMapper::toModel).toList(), found.getTotalElements());
    }

    @Override
    public List<Long> findExpiredIds(LocalDateTime now) {
        return articleJPARepository.findExpiredIds(now);
    }

    @Override
    @Transactional
    public boolean closeIfActive(Long id) {
        return articleJPARepository.closeIfActive(id) == 1;
    }

    @Override
    public Article create(Article article) {
        UserEntity userEntity = userJPArepository.findById(article.getSellerId())
                .orElseThrow(() -> new UserNotFoundException(article.getSellerId()));
        ArticleEntity articleEntity = articleMapper.toEntity(article);
        articleEntity.setSeller(userEntity);
        articleJPARepository.save(articleEntity);
        return articleMapper.toModel(articleEntity);
    }

    @Override
    @Transactional
    public Void delete(Long id) {
        articleJPARepository.delete(articleJPARepository.findById(id).orElseThrow(ArticleNotFoundException::new));
        return null;
    }

    @Override
    @Transactional
    public Article update(Article article) {
        ArticleEntity entity = articleJPARepository.findById(article.getId())
                .orElseThrow(ArticleNotFoundException::new);
        articleMapper.updateEntity(entity, article);
        return articleMapper.toModel(articleJPARepository.save(entity));
    }

    @Override
    @Transactional
    public Article patch(Article article) {
        ArticleEntity entity = articleJPARepository.findById(article.getId())
                .orElseThrow(ArticleNotFoundException::new);

        articleMapper.ToModelPatch(entity, article);

        ArticleEntity saved = articleJPARepository.save(entity);
        return articleMapper.toModel(saved);
    }

    @Override
    public List<Article> findBySeller(Long sellerId) {

        List<ArticleEntity> entities = articleJPARepository.findBySellerId(sellerId);
        return entities.stream()
                .map(articleMapper::toModel)
                .filter(article -> !article.isSellerBlocked())
                .toList();
    }
    @Override
    public List<Article> findByCategory(ArticleCategory category) {
        return articleJPARepository.findByCategoryOrderByClosingDateAsc(category).stream()
                .map(articleMapper::toModel)
                .filter(article -> !article.isSellerBlocked())
                .toList();
    }

    @Override
    public List<Article> search(String text) {
        return articleJPARepository
                .findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByClosingDateAsc(text, text)
                .stream()
                .map(articleMapper::toModel)
                .filter(article -> !article.isSellerBlocked())
                .toList();
    }

    @Override
    public void updatePriceAndWinner(Long articleId, BigDecimal newPrice, Long winnerId) {
        articleJPARepository.updatePriceAndWinner(articleId, newPrice, winnerId);
    }

    @Override
    public List<Article> findAllArticlesByIds(List<Long> list) {
        List<ArticleEntity> entities = articleJPARepository.findByIdIn(list);
        return entities.stream()
                .map(articleMapper::toModel)
                .toList();
    }

}
