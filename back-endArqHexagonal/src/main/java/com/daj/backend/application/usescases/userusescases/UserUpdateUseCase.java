package com.daj.backend.application.usescases.userusescases;

import org.springframework.context.ApplicationEventPublisher;
import com.daj.backend.application.events.PhotoDiscarded;
import com.daj.backend.domain.exceptions.UsernameAlreadyExistsException;
import com.daj.backend.domain.exceptions.EmailAlreadyExistsException;
import com.daj.backend.domain.exceptions.UserNotFoundException;
import com.daj.backend.domain.models.ImageData;
import com.daj.backend.domain.models.User;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import com.daj.backend.domain.ports.userports.in.UserUpdate;
import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
public class UserUpdateUseCase implements UserUpdate {

    private final UserRepository userRepository;
    private final ImageRepository imageRepository;
    private final ApplicationEventPublisher events;

    @Override
    @Transactional
    public User apply(Long id, User userChanges, ImageData imageData) {
        User existingUser = userRepository.getUser(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        if (userChanges.getEmail() != null && !userChanges.getEmail().equals(existingUser.getEmail())) {
            if (userRepository.existsByEmail(userChanges.getEmail())) {
                throw new EmailAlreadyExistsException(userChanges.getEmail());
            }
        }

        if (userChanges.getUsername() != null && !userChanges.getUsername().equals(existingUser.getUsername())
                && userRepository.existsByUsername(userChanges.getUsername())) {
            throw new UsernameAlreadyExistsException(userChanges.getUsername());
        }

        if (imageData != null) {
            String urlCompleta = imageRepository.save(imageData);
            userChanges.setProfilePhotoUrl(urlCompleta);
            if (existingUser.getProfilePhotoUrl() != null) {
                events.publishEvent(new PhotoDiscarded(existingUser.getProfilePhotoUrl()));
            }
        }

        return userRepository.patch(id, userChanges);
    }
}
