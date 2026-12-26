package com.daj.backend.domain.models;

import java.util.List;

/** Una pagina de resultados y cuantos hay en total. */
public record PageResult<T>(List<T> items, long total) {
}
