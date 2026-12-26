package com.daj.backend.applicationtest.bidusescasestest;

import com.daj.backend.application.usescases.bidusescases.BidGetByUserUseCase;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.Bid;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.bidports.out.BidRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BidGetByUserUseCaseTest {

    @Mock
    private BidRepository bidRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BidGetByUserUseCase useCase;

    @Test
    @DisplayName("Debe devolver lista de pujas si el usuario existe")
    void shouldReturnBids_WhenUserExists() {
        Long userId = 5L;
        User mockUser = User.builder().id(userId).username("Juan").build();
        List<Bid> mockBids = List.of(
                Bid.builder().id(1L).amount(new BigDecimal("50")).usuarioId(userId).build(),
                Bid.builder().id(2L).amount(new BigDecimal("60")).usuarioId(userId).build()
        );

        when(userRepository.getUser(userId)).thenReturn(Optional.of(mockUser));
        when(bidRepository.findByUser(userId)).thenReturn(mockBids);

        List<Bid> result = useCase.apply(userId);

        assertNotNull(result);
        assertEquals(2, result.size());

        verify(userRepository).getUser(userId);
        verify(bidRepository).findByUser(userId);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el usuario no existe y NO buscar pujas")
    void shouldThrowException_WhenUserDoesNotExist() {
        Long nonExistentUserId = 99L;
        when(userRepository.getUser(nonExistentUserId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            useCase.apply(nonExistentUserId);
        });
        verify(userRepository).getUser(nonExistentUserId);
        verify(bidRepository, never()).findByUser(any());
    }
}
