package com.daj.backend.infra.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import java.awt.*;
import java.net.URI;

@Slf4j
@Component
@Profile("dev")
public class BrowserLauncher {

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {
        // Spring dice siempre que no hay pantalla; al quitarlo, Java lo comprueba de verdad.
        // En Docker o en GitHub Actions no la hay, y no se abre nada.
        System.clearProperty("java.awt.headless");
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI("http://localhost:8080/index.html"));
            }
        } catch (Exception e) {
           log.error("No se pudo abrir el navegador automáticamente.",e);
        }
    }
}