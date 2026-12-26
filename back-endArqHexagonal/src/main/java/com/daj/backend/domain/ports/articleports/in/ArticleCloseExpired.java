package com.daj.backend.domain.ports.articleports.in;

public interface ArticleCloseExpired {
    /** Cierra las subastas cuya fecha ya ha pasado y devuelve cuantas ha cerrado. */
    int apply();
}
