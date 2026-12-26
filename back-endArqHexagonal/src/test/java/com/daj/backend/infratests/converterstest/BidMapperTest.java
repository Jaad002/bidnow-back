package com.daj.backend.infratests.converterstest;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.infra.converters.BidMapper;
import com.daj.backend.infra.dto.biddto.BidRequest;
import com.daj.backend.infra.dto.biddto.BidResponse;
import com.daj.backend.infra.entities.ArticleEntity;
import com.daj.backend.infra.entities.BidEntity;
import com.daj.backend.infra.entities.UserEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.instancio.Instancio;
import static org.instancio.Select.field;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BidMapperTest {

    private final BidMapper mapper = Mappers.getMapper(BidMapper.class);


    @Test
    @DisplayName("Debe mapear Entity a Model correctamente")
    void shouldMapEntityToModel() {

        BidEntity entity = Instancio.of(BidEntity.class)
                .set(field(BidEntity::getId), 1L)
                .set(field(BidEntity::getAmount), new BigDecimal("100.50"))
                .set(field(UserEntity::getId), 50L)
                .set(field(ArticleEntity::getId), 10L)
                .create();

        Bid model = mapper.toModel(entity);

        assertNotNull(model);
        assertEquals(1L, model.getId());
        assertEquals(new BigDecimal("100.50"), model.getAmount());
        assertEquals(50L, model.getUsuarioId(), "El ID del usuario no se mapeó bien");
        assertEquals(10L, model.getArticuloId(), "El ID del artículo no se mapeó bien");
    }

    @Test
    @DisplayName("Debe mapear Request a Model")
    void shouldMapRequestToModel() {

        BidRequest request = new BidRequest(
                new BigDecimal("200.00"),
                5L,
                1L
        );

        request.setAmount(new BigDecimal("200.00"));
        request.setArticuloId(5L);

        Bid model = mapper.toModel(request);
        assertNotNull(model);
        assertEquals(new BigDecimal("200.00"), model.getAmount());
    }

    @Test
    @DisplayName("Debe mapear Model a Response")
    void shouldMapModelToResponse() {
        Bid model = Bid.builder()
                .id(99L)
                .amount(new BigDecimal("300.00"))
                .usuarioId(33L)
                .build();

        BidResponse response = mapper.toResponse(model);

        assertNotNull(response);
        assertEquals(99L, response.getId());
        assertEquals(new BigDecimal("300.00"), response.getAmount());
    }
}