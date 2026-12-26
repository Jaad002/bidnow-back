package com.daj.backend.domain.exceptions;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(Long id) {
        super("No existe el usuario " + id + ".");    }
}