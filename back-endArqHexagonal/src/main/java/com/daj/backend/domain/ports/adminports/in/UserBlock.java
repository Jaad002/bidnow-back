package com.daj.backend.domain.ports.adminports.in;

public interface UserBlock {
    void apply(Long userId, boolean blocked);
}
