-- Recuperar la contraseña: un codigo por usuario, guardado como huella (SHA-256).
CREATE TABLE password_reset_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- Al cambiar la contraseña, las sesiones abiertas antes de esta fecha dejan de valer.
ALTER TABLE users ADD COLUMN password_changed_at TIMESTAMP NULL;

ALTER TABLE articles MODIFY COLUMN description VARCHAR(2000);

-- Para encontrar rapido las subastas abiertas y las que toca cerrar.
CREATE INDEX idx_articles_state_closing ON articles (article_state, closing_date);
