package com.daj.backend.infra.config;

import com.daj.backend.domain.ports.userports.out.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Da permisos de administrador, al arrancar, a las cuentas de APP_ADMIN_EMAILS (separadas por comas).
 * La cuenta tiene que existir ya: asi nadie se hace administrador registrandose con ese correo.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSetup {

    private final UserRepository userRepository;

    @Value("${app.admin.emails:}")
    private List<String> emails;

    @EventListener(ApplicationReadyEvent.class)
    public void giveAdminRole() {
        for (String email : emails) {
            // El correo no se escribe en el registro: es un dato personal.
            if (userRepository.makeAdmin(email.trim())) {
                log.info("Administrador configurado");
            } else {
                log.warn("Un correo de APP_ADMIN_EMAILS no tiene cuenta: registrala y reinicia");
            }
        }
    }
}
