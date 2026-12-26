package com.daj.backend.infra.security;

public class TooManyAttemptsException extends RuntimeException {
    public TooManyAttemptsException() {
        super("Demasiados intentos fallidos. Espera 15 minutos y vuelve a probar.");
    }
}
