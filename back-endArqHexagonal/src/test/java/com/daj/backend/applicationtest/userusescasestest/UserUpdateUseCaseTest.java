package com.daj.backend.applicationtest.userusescasestest;

import com.daj.backend.application.events.PhotoDiscarded;
import org.springframework.context.ApplicationEventPublisher;
import com.daj.backend.application.usescases.userusescases.UserUpdateUseCase;
import com.daj.backend.domain.exceptions.EmailAlreadyExistsException;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserUpdateUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ImageRepository imageRepository;

    @Mock
    private ApplicationEventPublisher events;

    @InjectMocks
    private UserUpdateUseCase userUpdateUseCase;

    @Test
    @DisplayName("Debe actualizar email y foto si todo es correcto")
    void shouldUpdateUser_WhenEmailChangedAndImageProvided() {
        Long userId = 1L;
        User existingUser = User.builder().id(userId).email("viejo@mail.com").username("user1")
                .profilePhotoUrl("http://storage/vieja.jpg").build();
        User changes = User.builder().email("nuevo@mail.com").username("user1_mod").build();

        ImageData fakeImage = ImageData.builder().name("perfil.jpg").content(new ByteArrayInputStream(new byte[0])).build();
        String fakeUrl = "http://storage/perfil.jpg";

        when(userRepository.getUser(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("nuevo@mail.com")).thenReturn(false);
        when(imageRepository.save(fakeImage)).thenReturn(fakeUrl);
        when(userRepository.patch(eq(userId), any(User.class))).thenAnswer(i -> i.getArgument(1));

        User result = userUpdateUseCase.apply(userId, changes, fakeImage);

        assertNotNull(result);
        assertEquals(fakeUrl, result.getProfilePhotoUrl());

        verify(userRepository).existsByEmail("nuevo@mail.com");
        verify(imageRepository).save(fakeImage);
        verify(events).publishEvent(new PhotoDiscarded("http://storage/vieja.jpg"));
        verify(userRepository).patch(userId, changes);
    }

    @Test
    @DisplayName("Debe actualizar sin validar email ni guardar foto si no cambian")
    void shouldUpdateUser_WhenNoImageAndSameEmail() {
        Long userId = 1L;
        String email = "mismo@mail.com";

        User existingUser = User.builder().id(userId).email(email).build();
        User changes = User.builder().email(email).username("nombreNuevo").build();
        when(userRepository.getUser(userId)).thenReturn(Optional.of(existingUser));
        userUpdateUseCase.apply(userId, changes, null);
        verify(userRepository).patch(userId, changes);

        verify(userRepository, never()).existsByEmail(anyString());
        verify(imageRepository, never()).save(any());
    }


    @Test
    @DisplayName("Debe lanzar excepción si el nuevo email ya existe")
    void shouldThrowException_WhenNewEmailExists() {

        Long userId = 1L;
        User existingUser = User.builder().id(userId).email("soyyo@mail.com").build();
        User changes = User.builder().email("ocupado@mail.com").build();

        when(userRepository.getUser(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmail("ocupado@mail.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> {
            userUpdateUseCase.apply(userId, changes, null);
        });

        verify(userRepository, never()).patch(any(), any());
    }

    @Test
    @DisplayName("Debe lanzar excepción si el usuario a editar no existe")
    void shouldThrowException_WhenUserNotFound() {
        Long userId = 99L;
        when(userRepository.getUser(userId)).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> {
            userUpdateUseCase.apply(userId, User.builder().build(), null);
        });
    }
}