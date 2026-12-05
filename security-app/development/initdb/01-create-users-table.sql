CREATE TABLE IF NOT EXISTS users (
    id           INT GENERATED ALWAYS AS IDENTITY NOT NULL,
    email        VARCHAR(255) NOT NULL,
    password     VARCHAR(255) NOT NULL,
    attempts     INT NOT NULL DEFAULT 0,
    block_until  TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE (email)
);
