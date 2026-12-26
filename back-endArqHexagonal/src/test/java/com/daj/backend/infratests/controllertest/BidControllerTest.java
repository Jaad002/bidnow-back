package com.daj.backend.infratests.controllertest;

import com.daj.backend.infra.converters.ArticleMapper;
import com.daj.backend.domain.exceptions.BidNotFoundException;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.in.*;
import com.daj.backend.infra.controllers.BidController;
import com.daj.backend.infra.converters.BidMapper;
import com.daj.backend.infra.dto.biddto.BidResponse;
import com.google.api.client.util.DateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BidController.class)
public class BidControllerTest extends AbstractControllerTest{


    @MockitoBean private  BidGet bidGet;
    @MockitoBean private  BidGetAll bidGetAll;
    @MockitoBean private  BidCreate bidCreate;
    @MockitoBean private  BidGetAllByUser bidGetAllByUser;
    @MockitoBean private  BidGetAllByArticle bidGetAllByArticle;
    @MockitoBean private  BidMapper bidMapper;
    @MockitoBean private  BidGetMine bidGetMine;
    @MockitoBean private  ArticleMapper articleMapper;

    @Test
    @DisplayName("GET /bid/{id} - Debe retornar 200 y el JSON de la puja")
    void getBidById_ShouldReturn200() throws Exception {
        Long id = 1L;

        Bid bidSimulada = Bid.builder()
                .id(id)
                .amount(new BigDecimal("150.00"))
                .usuarioId(50L)
                .articuloId(10L)
                .build();

        BidResponse response = new BidResponse();
        response.setId(id);
        response.setAmount(new BigDecimal("150.00"));

        when(bidGet.apply(id)).thenReturn(bidSimulada);
        when(bidMapper.toResponse(bidSimulada)).thenReturn(response);

        mockMvc.perform(get("/v1/bid/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amount").value(150.00));
    }

    @Test
    @DisplayName("GET /bid/{id} - Debe retornar 404")
    void shouldbereturnBidNotFoundExcetionWhenNotExists() throws Exception{
        Long idNotExisting = 10L;
        when(bidGet.apply(idNotExisting)).thenThrow(new BidNotFoundException());
        mockMvc.perform(get("/v1/bid/{id}", idNotExisting)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }


}
