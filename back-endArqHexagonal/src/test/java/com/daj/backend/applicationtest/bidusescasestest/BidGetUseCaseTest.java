package com.daj.backend.applicationtest.bidusescasestest;

import com.daj.backend.application.usescases.bidusescases.BidGetUseCase;
import com.daj.backend.domain.exceptions.BidNotFoundException;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidGetUseCaseTest {

    @Mock
    private BidRepository bidRepository;

    @InjectMocks
    private BidGetUseCase bidGetUseCase;

    @Test
    @DisplayName("Debe retornar la puja cuando el ID existe")
    void shouldReturnBid_WhenIdExists() {
        Long bidId = 1L;
        Bid expectedBid = Bid.builder()
                .id(bidId)
                .amount(new BigDecimal("150.00"))
                .build();

        when(bidRepository.getBid(bidId)).thenReturn(Optional.of(expectedBid));

        Bid result = bidGetUseCase.apply(bidId);

        assertNotNull(result);
        assertEquals(bidId, result.getId());
        assertEquals(new BigDecimal("150.00"), result.getAmount());

        verify(bidRepository).getBid(bidId);
    }

    @Test
    @DisplayName("Debe lanzar BidNotFoundException cuando el ID no existe")
    void shouldThrowException_WhenIdDoesNotExist() {
        Long nonExistentId = 999L;

        when(bidRepository.getBid(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(BidNotFoundException.class, () -> {
            bidGetUseCase.apply(nonExistentId);
        });

        verify(bidRepository).getBid(nonExistentId);
    }
}