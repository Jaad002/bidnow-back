package com.daj.backend.domain.ports.passwordports.in;

public interface PasswordChange {
    void apply(Long userId, String currentPassword, String newPassword);
}
