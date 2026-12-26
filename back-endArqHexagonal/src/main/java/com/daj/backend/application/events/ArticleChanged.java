package com.daj.backend.application.events;

/** Ha cambiado el precio, el ganador o el estado: quien este mirando la subasta tiene que verlo ya. */
public record ArticleChanged(Long articleId) {
}
