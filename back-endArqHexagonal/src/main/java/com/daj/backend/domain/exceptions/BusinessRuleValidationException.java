package com.daj.backend.domain.exceptions;

public class BusinessRuleValidationException extends RuntimeException {


    public BusinessRuleValidationException(String message) {
        super(message);
    }


    public BusinessRuleValidationException(String message, Throwable cause) {
        super(message, cause);
    }

    public BusinessRuleValidationException() {
        super("A core business rule has been violated.");
    }
}