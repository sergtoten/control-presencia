CREATE TABLE users (
    id          CHAR(36)    PRIMARY KEY,
    dni         CHAR(9)    NOT NULL UNIQUE,
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(254) NOT NULL UNIQUE,
    created_at  TIMESTAMP   NOT NULL
);

CREATE TABLE credentials (
    user_id         CHAR(36)        PRIMARY KEY ,
    password_hash   VARCHAR(255)    NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE sessions (
    token   CHAR(64)    PRIMARY KEY,
    user_id CHAR(36)    NOT NULL,
    created_at  TIMESTAMP NOT NULL,
    expires_at  TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sessions_expires_at (expires_at)
);
