package com.daj.backend.domain.exceptions;


public class ArticleNotFoundException extends RuntimeException {
    public ArticleNotFoundException() {
        super("No existe ese artículo.");
    }
}

