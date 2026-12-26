package com.daj.backend.infra.repositories.adapters;

import com.daj.backend.domain.exceptions.UserNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import com.daj.backend.domain.exceptions.ArticleNotFoundException;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.infra.converters.BidMapper;
import com.daj.backend.infra.entities.ArticleEntity;
import com.daj.backend.infra.entities.BidEntity;
import com.daj.backend.infra.entities.UserEntity;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.ArticleJPARepository;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.BidJPARepository;
import com.daj.backend.infra.repositories.mongorepositories.jparepositories.UserJPArepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@AllArgsConstructor
@Component
public class BidJPArepositoryAdapter implements BidRepository {

    private final ArticleJPARepository articleJPARepository;
    private final UserJPArepository userJPArepository;
    private final BidJPARepository bidJPARepository;
    private final BidMapper bidMapper;

    @Override
    public Optional<Bid> getBid(Long id) {
        return bidJPARepository.findById(id)
                .map(bidMapper::toModel);
    }

    @Override
    public List<Bid> getAll() {
        return bidJPARepository.findAll().stream()
                .map(bidMapper::toModel)
                .toList();
    }

    @Override
    public Bid create(Bid bid) {
        UserEntity userEntity = userJPArepository.findById(bid.getUsuarioId())
                .orElseThrow(() -> new UserNotFoundException(bid.getUsuarioId()));
        ArticleEntity articleEntity = articleJPARepository.findById(bid.getArticuloId())
                .orElseThrow(ArticleNotFoundException::new);
        BidEntity bidEntity = bidMapper.toEntity(bid);
        bidEntity.setUser(userEntity);
        bidEntity.setArticle(articleEntity);
        bidJPARepository.save(bidEntity);
        return bidMapper.toModel(bidEntity);
    }

    @Override
    public Void delete(Long id) {
        return null;
    }


    @Override
    public List<Bid> findByUser(Long userId) {
        List<BidEntity> entities = bidJPARepository.findByUser_Id(userId);
        return entities.stream()
                .map(bidMapper::toModel)
                .toList();
    }

    @Override
    public List<Bid> findByArticle(Long articleId) {
        List<BidEntity> entities = bidJPARepository.findByArticle_Id(articleId);
        return entities.stream()
                .map(bidMapper::toModel)
                .toList();
    }

    @Override
    public boolean existsByArticleIdAndUserId(Long articleId, Long userId) {
        return bidJPARepository.existsByArticleIdAndUserId(articleId,userId);
    }

    @Override
    public List<Long> findOpenArticleIdsByUser(Long userId) {
        return bidJPARepository.findOpenArticleIdsByUser(userId);
    }

    @Override
    @Transactional
    public void deleteByArticleAndUser(Long articleId, Long userId) {
        bidJPARepository.deleteByArticleAndUser(articleId, userId);
    }

    @Override
    public Optional<Bid> findHighest(Long articleId) {
        return bidJPARepository.findFirstByArticle_IdOrderByAmountDesc(articleId).map(bidMapper::toModel);
    }
}
