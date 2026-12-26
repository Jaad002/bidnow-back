package com.daj.backend.domain.exceptions;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String username) {
        super("El username " + username + " ya está registrado.");
    }
}