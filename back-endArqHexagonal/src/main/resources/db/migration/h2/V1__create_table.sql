
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) UNIQUE NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    profile_photo_url VARCHAR(255),
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP()
);

CREATE TABLE articles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    image VARCHAR(255),
    starting_price DECIMAL(19, 2) NOT NULL,
    current_price DECIMAL(19, 2),
    category VARCHAR(50),
    publication_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP(),
    closing_date TIMESTAMP NOT NULL,
    article_state VARCHAR(20) DEFAULT 'ACTIVE' NOT NULL,
    seller_id BIGINT NOT NULL,
    winner_id BIGINT,


    CONSTRAINT fk_seller
        FOREIGN KEY (seller_id)
        REFERENCES users (id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_winner
        FOREIGN KEY (winner_id)
        REFERENCES users (id)
        ON DELETE SET NULL
);

CREATE TABLE bids (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    amount DECIMAL(19, 2) NOT NULL,
    bid_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP(),

    article_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,

    CONSTRAINT fk_article_bid
        FOREIGN KEY (article_id)
        REFERENCES articles (id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_bid
        FOREIGN KEY (user_id)
        REFERENCES users (id)
        ON DELETE RESTRICT
);

CREATE TABLE notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_email VARCHAR(255),
    subject VARCHAR(255),
    body TEXT,
    user_id BIGINT,
    sent BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP()
);