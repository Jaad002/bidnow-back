package com.daj.backend.domain.ports.passwordports.in;

public interface PasswordReset {
    void apply(String token, String newPassword);
}
