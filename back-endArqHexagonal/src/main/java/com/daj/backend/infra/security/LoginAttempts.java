package com.daj.backend.infra.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Frena a quien prueba contraseñas sin parar: tras 10 fallos seguidos, hay que esperar 15 minutos.
 * Se cuenta por cuenta y dirección de red. Detrás de un proxy (Traefik, CloudFront) la dirección que
 * llega es la del proxy, así que en producción cuenta, en la práctica, por cuenta. No se usa la cabecera
 * X-Forwarded-For porque quien ataca podría inventársela y saltarse el límite.
 * Vive en memoria: si algún día hay varias copias de la aplicación, cada una lleva su cuenta.
 */
@Component
public class LoginAttempts {

    static final int MAX_FAILURES = 10;
    static final Duration WAIT = Duration.ofMinutes(15);
    /** Tope de memoria: al llegar, se olvidan los más antiguos. */
    private static final int MAX_ENTRIES = 10_000;

    private record Failures(int count, Instant last) {
    }

    private final Clock clock;
    private final Map<String, Failures> failures = Collections.synchronizedMap(new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Failures> eldest) {
            return size() > MAX_ENTRIES;
        }
    });

    @Autowired
    public LoginAttempts() {
        this(Clock.systemUTC());
    }

    LoginAttempts(Clock clock) {
        this.clock = clock;
    }

    public void check(String email, String address) {
        Failures previous = failures.get(key(email, address));
        if (previous != null && previous.count() >= MAX_FAILURES && !isOld(previous)) {
            throw new TooManyAttemptsException();
        }
    }

    public void failed(String email, String address) {
        failures.compute(key(email, address), (key, previous) ->
                new Failures(previous == null || isOld(previous) ? 1 : previous.count() + 1, clock.instant()));
    }

    public void succeeded(String email, String address) {
        failures.remove(key(email, address));
    }

    private boolean isOld(Failures previous) {
        return previous.last().plus(WAIT).isBefore(clock.instant());
    }

    private static String key(String email, String address) {
        return email.trim().toLowerCase(Locale.ROOT) + '|' + address;
    }
}
