package com.daj.backend.infra.converters;

import com.daj.backend.domain.models.Bid;
import com.daj.backend.infra.dto.biddto.BidRequest;
import com.daj.backend.infra.dto.biddto.BidResponse;
import com.daj.backend.infra.entities.BidEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BidMapper {

    @Mapping(target = "articuloId", source = "article.id")
    @Mapping(target = "usuarioId", source = "user.id")
    Bid toModel(BidEntity bidEntity);
    BidEntity toEntity(Bid bid);
    Bid toModel(BidRequest bidRequest);
    BidResponse toResponse(Bid model);

    @Mapping(target = "articuloId", source = "article.id")
    @Mapping(target = "usuarioId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    @Mapping(target = "profilePhotoUrl", source = "user.profilePhotoUrl")
    BidResponse toResponse(BidEntity bidEntity);
}
