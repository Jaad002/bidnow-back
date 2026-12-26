package com.daj.backend.applicationtest.userusescasestest;

import com.daj.backend.application.usescases.userusescases.UserGetAllUseCase;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserGetAllUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserGetAllUseCase userGetAllUseCase;

    @Test
    @DisplayName("Debe retornar la lista de usuarios cuando existen en el repositorio")
    void shouldReturnListOfUsers_WhenUsersExist() {
        User user1 = User.builder().id(1L).username("Juan").email("juan@mail.com").build();
        User user2 = User.builder().id(2L).username("Maria").email("maria@mail.com").build();

        List<User> fakeList = List.of(user1, user2);
        when(userRepository.getAll()).thenReturn(fakeList);
        List<User> result = userGetAllUseCase.get();
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Juan", result.get(0).getUsername());
        verify(userRepository, times(1)).getAll();
    }

    @Test
    @DisplayName("Debe retornar una lista vacía si no hay usuarios")
    void shouldReturnEmptyList_WhenNoUsers() {
        when(userRepository.getAll()).thenReturn(Collections.emptyList());

        List<User> result = userGetAllUseCase.get();
        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(userRepository, times(1)).getAll();
    }
}