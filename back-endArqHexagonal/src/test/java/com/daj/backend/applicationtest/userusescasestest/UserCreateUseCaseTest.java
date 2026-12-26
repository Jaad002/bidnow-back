package com.daj.backend.applicationtest.userusescasestest;

import com.daj.backend.application.usescases.userusescases.UserCreateUseCase;
import com.daj.backend.domain.exceptions.EmailAlreadyExistsException;
import com.daj.backend.domain.exceptions.UsernameAlreadyExistsException;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserCreateUseCaseTest {

    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserCreateUseCase userCreateUseCase;

    @Test
    @DisplayName("Debe crear el usuario cuando el email y username están libres")
    void shouldCreateUser_WhenEmailAndUsernameAreUnique() {
        User inputUser = User.builder()
                .email("nuevo@test.com")
                .username("usuarioNuevo")
                .password("1234")
                .build();

        User createdUser = User.builder()
                .id(1L)
                .email("nuevo@test.com")
                .username("usuarioNuevo")
                .build();

        when(userRepository.existsByEmail(inputUser.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(inputUser.getUsername())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("password_encriptada_falsa");
        when(userRepository.create(inputUser)).thenReturn(createdUser);

        User result = userCreateUseCase.apply(inputUser);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(userRepository).create(inputUser);
    }

    @Test
    @DisplayName("Debe lanzar excepción si el EMAIL ya existe y NO crear usuario")
    void shouldThrowException_WhenEmailExists() {
        User inputUser = User.builder().email("duplicado@test.com").build();
        when(userRepository.existsByEmail(inputUser.getEmail())).thenReturn(true);
        assertThrows(EmailAlreadyExistsException.class, () -> {
            userCreateUseCase.apply(inputUser);
        });

        verify(userRepository).existsByEmail(inputUser.getEmail());
        verify(userRepository, never()).existsByUsername(anyString());
        verify(userRepository, never()).create(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el USERNAME ya existe y NO crear usuario")
    void shouldThrowException_WhenUsernameExists() {
        User inputUser = User.builder()
                .email("libre@test.com")
                .username("ocupado")
                .build();

        when(userRepository.existsByEmail(inputUser.getEmail())).thenReturn(false);
        when(userRepository.existsByUsername(inputUser.getUsername())).thenReturn(true);
        assertThrows(UsernameAlreadyExistsException.class, () -> {
            userCreateUseCase.apply(inputUser);
        });
        verify(userRepository).existsByEmail(inputUser.getEmail());
        verify(userRepository).existsByUsername(inputUser.getUsername());
        verify(userRepository, never()).create(any());
    }
}