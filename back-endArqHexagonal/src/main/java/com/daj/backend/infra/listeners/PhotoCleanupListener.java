package com.daj.backend.infra.listeners;

import com.daj.backend.application.events.PhotoDiscarded;
import com.daj.backend.domain.ports.articleports.out.ImageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** Borra la foto cuando el cambio ya esta guardado. Si falla, solo queda un archivo de sobra. */
@Slf4j
@Component
@RequiredArgsConstructor
public class PhotoCleanupListener {

    private final ImageRepository imageRepository;

    @Async("applicationTaskExecutor")
    @TransactionalEventListener(fallbackExecution = true)
    public void deletePhoto(PhotoDiscarded photo) {
        try {
            imageRepository.delete(photo.url());
        } catch (RuntimeException e) {
            log.warn("No se ha podido borrar una foto que ya no se usa", e);
        }
    }
}
