package com.daj.backend.infra.converters;

import com.daj.backend.infra.dto.articledto.request.ArticleUpdateRequest;
import com.daj.backend.domain.models.Article;
import com.daj.backend.infra.dto.articledto.request.ArticleRequest;
import com.daj.backend.infra.dto.articledto.response.ArticleResponse;
import com.daj.backend.infra.entities.ArticleEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ArticleMapper {

    @Mapping(target = "sellerId", source = "seller.id")
    @Mapping(target = "winnerId", source = "winner.id")
    @Mapping(target = "sellerName", source = "seller.username")
    @Mapping(target = "sellerPhotoUrl", source = "seller.profilePhotoUrl")
    @Mapping(target = "winnerName", source = "winner.username")
    @Mapping(target = "sellerBlocked", source = "seller.blocked")
    @Mapping(target = "bidsCount", defaultValue = "0")
    Article toModel(ArticleEntity entity);
    @Mapping(target = "seller", ignore = true)
    ArticleEntity toEntity(Article model);
    ArticleResponse toResponse(Article model);
    @Mapping(target ="image" ,ignore = true)
    Article toModel(ArticleRequest dto);

    Article toModel(ArticleUpdateRequest dto);

    /** Cambia los datos editables y conserva vendedor, foto, pujas, estado y fecha de publicacion. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "currentPrice", ignore = true)
    @Mapping(target = "publicationDate", ignore = true)
    @Mapping(target = "articleState", ignore = true)
    @Mapping(target = "seller", ignore = true)
    @Mapping(target = "winner", ignore = true)
    @Mapping(target = "bids", ignore = true)
    @Mapping(target = "bidsCount", ignore = true)
    void updateEntity(@MappingTarget ArticleEntity target, Article source);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "publicationDate", ignore = true)
    @Mapping(target = "articleState", ignore = true)
    @Mapping(target = "bidsCount", ignore = true)
    void ToModelPatch(@MappingTarget ArticleEntity target, Article source);

}

