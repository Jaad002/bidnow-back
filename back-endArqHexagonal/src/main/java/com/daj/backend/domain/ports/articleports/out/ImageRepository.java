package com.daj.backend.domain.ports.articleports.out;

import com.daj.backend.domain.models.ImageData;

public interface ImageRepository {
    String save(ImageData imageData);

    /** Borra una foto guardada por la aplicacion. Las direcciones de fuera se ignoran. */
    void delete(String url);
}
