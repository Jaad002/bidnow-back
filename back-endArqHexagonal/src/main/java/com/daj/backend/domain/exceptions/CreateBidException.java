package com.daj.backend.domain.exceptions;

public class CreateBidException extends RuntimeException{
    public CreateBidException() {
        super("No puedes pujar: ese artículo no existe.");
    }
}
