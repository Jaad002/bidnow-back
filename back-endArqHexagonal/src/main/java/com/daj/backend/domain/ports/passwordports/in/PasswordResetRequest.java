package com.daj.backend.domain.ports.passwordports.in;

public interface PasswordResetRequest {
    /** Envia el enlace si la cuenta existe. Si no existe, no lo dice. */
    void apply(String email);
}
