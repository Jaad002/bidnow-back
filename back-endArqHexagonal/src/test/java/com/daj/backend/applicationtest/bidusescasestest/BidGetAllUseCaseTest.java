package com.daj.backend.applicationtest.bidusescasestest;
import com.daj.backend.application.usescases.bidusescases.BidGetAllUseCase;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidGetAllUseCaseTest {

    @Mock
    private BidRepository bidRepository;

    @InjectMocks
    private BidGetAllUseCase bidGetAllUseCase;

    @Test
    @DisplayName("Debe retornar una lista de pujas cuando existen en el repositorio")
    void shouldReturnListOfBids_WhenBidsExist() {

        Bid bid1 = Bid.builder().id(1L).amount(new BigDecimal("100.00")).build();
        Bid bid2 = Bid.builder().id(2L).amount(new BigDecimal("200.00")).build();
        List<Bid> fakeList = List.of(bid1, bid2);

        when(bidRepository.getAll()).thenReturn(fakeList);

        List<Bid> result = bidGetAllUseCase.get();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(new BigDecimal("100.00"), result.get(0).getAmount());

        verify(bidRepository, times(1)).getAll();
    }


    @Test
    @DisplayName("Debe retornar una lista vacía si no hay pujas")
    void shouldReturnEmptyList_WhenNoBids() {
        when(bidRepository.getAll()).thenReturn(Collections.emptyList());

        List<Bid> result = bidGetAllUseCase.get();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(bidRepository, times(1)).getAll();
    }
}