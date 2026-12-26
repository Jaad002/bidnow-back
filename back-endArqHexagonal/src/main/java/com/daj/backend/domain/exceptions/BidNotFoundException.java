package com.daj.backend.domain.exceptions;

public class BidNotFoundException extends RuntimeException{
    public BidNotFoundException() {
        super("No existe esa puja.");
    }
}
